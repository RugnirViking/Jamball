package game;

import events.EventListener;
import events.eventTypes.*;

import java.util.*;
import java.util.function.Function;

public class GameBattingStatsView implements EventListener {

    /** Optional: resolve a runnerId from RunScored → Batter (if your RunScored uses ids). */
    private final Function<String, Batter> runnerResolver;

    /** Stats keyed by batter name (simple & robust without equals/hashCode on Batter). */
    private final Map<String, Line> lines = new LinkedHashMap<>();

    public GameBattingStatsView() { this.runnerResolver = null; }
    public GameBattingStatsView(Function<String, Batter> runnerResolver) { this.runnerResolver = runnerResolver; }

    private Line lineFor(Batter b) {
        return lines.computeIfAbsent(b.name, k -> new Line(b.name, b.number));
    }

    private Line lineForName(String name) {
        return lines.computeIfAbsent(name, k -> new Line(name, 0));
    }

    /* ======================= EVENTS ======================= */

    @Override public void on(GameEvent e) {
        // BallInPlay: credit hits/AB/PA/TB/RBI
        if (e instanceof BallInPlay bip) {
            Batter b = bip.batter();
            Line L = lineFor(b);
            L.pa++; L.ab++;
            switch (bip.hitType()) {
                case SINGLE -> { L.h++; L.b1++; L.tb += 1; }
                case DOUBLE -> { L.h++; L.b2++; L.tb += 2; }
                case TRIPLE -> { L.h++; L.b3++; L.tb += 3; }
                case HOME_RUN -> { L.h++; L.hr++; L.tb += 4; }
            }
            L.rbi += Math.max(0, bip.rbi());
            return;
        }

        // WalkIssued: PA, BB (no AB)
        if (e instanceof WalkIssued wi) {
            Batter b = wi.batter();
            Line L = lineFor(b);
            L.pa++; L.bb++;
            return;
        }

        // OutRecorded: PA (+AB unless sac), SO if strikeout
        if (e instanceof OutRecorded or) {
            if (or.subjectType() == SubjectType.BATTER) {
                Batter b = or.batter();
                Line L = lineFor(b);
                L.pa++;
                switch (or.outType()) {
                    case STRIKEOUT -> { L.so++; L.ab++; }
                    // If you add SACRIFICE_FLY / SACRIFICE_BUNT, do NOT add AB:
                    case CONTACT ->  { L.ab++; L.co++;  }
                    default -> { L.ab++; } // generic contact out counts an AB
                }
            }
            return;
        }

        // RunScored:
        if (e instanceof RunScored rs) {
            Batter scorer = rs.runner(); // if available
            if (scorer != null) {
                lineFor(scorer).r++;
                return;
            }
        }
    }

    /* ======================= OUTPUT ======================= */

    /** Simple table sorted by name. */
    public String toTable() {
        List<Line> rows = new ArrayList<>(lines.values());
        rows.sort(Comparator.comparing(l -> l.name.toLowerCase(Locale.ROOT)));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(
                "%-16s %3s %3s %3s %3s %3s %3s %3s %3s %3s %3s %4s %5s %6s %6s %6s%n",
                "Player","PA","AB","H","CO","1B","2B","3B","HR","BB","SO","RBI","TB","AVG","OBP","SLG"
        ));
        for (Line l : rows) {
            sb.append(String.format(
                    "%-16s %3d %3d %3d %3d %3d %3d %3d %3d %3d %3d %4d %5d %6s %6s %6s%n",
                    l.displayName(), l.pa, l.ab, l.h, l.co, l.b1, l.b2, l.b3, l.hr, l.bb, l.so, l.rbi, l.tb,
                    fmt(l.avg()), fmt(l.obp()), fmt(l.slg())
            ));
        }
        return sb.toString();
    }

    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        // Header (matches your table order)
        sb.append(String.join(",",
                "Player","PA","AB","H","CO","1B","2B","3B","HR","BB","SO","RBI","TB","AVG","OBP","SLG"
        )).append("\n");

        // Stable iteration order (same as toTable()).
        var rows = new java.util.ArrayList<>(lines.values());
        rows.sort(java.util.Comparator.comparing(l -> l.name.toLowerCase(java.util.Locale.ROOT)));

        for (Line l : rows) {
            sb.append(Csv.esc(l.displayName())).append(",")
                    .append(l.pa).append(",")
                    .append(l.ab).append(",")
                    .append(l.h).append(",")
                    .append(l.co).append(",")
                    .append(l.b1).append(",")
                    .append(l.b2).append(",")
                    .append(l.b3).append(",")
                    .append(l.hr).append(",")
                    .append(l.bb).append(",")
                    .append(l.so).append(",")
                    .append(l.rbi).append(",")
                    .append(l.tb).append(",")
                    .append(Csv.d3(l.avg())).append(",")
                    .append(Csv.d3(l.obp())).append(",")
                    .append(Csv.d3(l.slg()))
                    .append("\n");
        }
        return sb.toString();
    }

    public void writeCsv(java.nio.file.Path path)  {
        try {
            // Resolve absolute for safety; guard null parent
            java.nio.file.Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                java.nio.file.Files.createDirectories(parent);
            }
            java.nio.file.Files.writeString(
                    path,
                    toCsv(),
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                    java.nio.file.StandardOpenOption.WRITE
            );
        } catch (java.io.IOException ex) {
            throw new java.io.UncheckedIOException("Failed to write batting stats CSV to " + path, ex);
        }
    }

    @Override public String toString() { return toTable(); }

    private static String fmt(double x) {
        if (Double.isNaN(x)) return " .---";
        return String.format(Locale.ROOT, "%1.3f", x);
    }

    /* ======================= DATA ======================= */

    public static final class Line {
        public final String name;
        public final int number;

        public int pa, ab, h, b1, b2, b3, hr, bb, so, rbi, r, tb, co;

        public Line(String name, int number) {
            this.name = name; this.number = number;
        }

        public String displayName() {
            return number > 0 ? (name + " #" + number) : name;
        }

        /* -------- Derived rates -------- */
        public double avg() { return ab > 0 ? (double) h / ab : Double.NaN; }
        public double obp() {
            int denom = ab + bb; // (no HBP/SF in your model yet)
            int numer = h + bb;
            return denom > 0 ? (double) numer / denom : Double.NaN;
        }
        public double slg() { return ab > 0 ? (double) tb / ab : Double.NaN; }
        public double ops() {
            double o = obp(), s = slg();
            return (Double.isNaN(o) || Double.isNaN(s)) ? Double.NaN : (o + s);
        }
    }
}
