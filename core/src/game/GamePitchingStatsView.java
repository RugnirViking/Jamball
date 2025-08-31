package game;

import events.EventListener;
import events.eventTypes.*;

import java.util.*;
import java.util.function.Function;

public class GamePitchingStatsView implements EventListener {


    /** Keyed by pitcher name for robustness. */
    private final Map<String, Line> lines = new LinkedHashMap<>();

    private Line lineFor(Pitcher p) {
        return lines.computeIfAbsent(p.name, k -> new Line(p.name));
    }

    /* ======================= EVENTS ======================= */

    @Override public void on(GameEvent e) {
        // Count BF from AtBatStarted (one per PA against this pitcher)
        if (e instanceof AtBatStarted abs) {
            Pitcher p = abs.pitcher();
            lineFor(p).bf++;
            return;
        }

        // BallInPlay: hits (and HR) allowed by the pitcher
        if (e instanceof BallInPlay bip) {
            Pitcher p = bip.pitcher();
            Line L = lineFor(p);
            switch (bip.hitType()) {
                case SINGLE -> { L.h++; L.tbAgainst += 1; }
                case DOUBLE -> { L.h++; L.tbAgainst += 2; }
                case TRIPLE -> { L.h++; L.tbAgainst += 3; }
                case HOME_RUN -> { L.h++; L.hr++; L.tbAgainst += 4; }
            }
            return;
        }

        // WalkIssued: BB against pitcher (does not change AB/IP directly)
        if (e instanceof WalkIssued wi) {
            Pitcher p = wi.pitcher();
            lineFor(p).bb++;
            return;
        }

        // OutRecorded: increment outs, and SO if strikeout (note: one OutRecorded == one out assumed)
        if (e instanceof OutRecorded or) {
            Pitcher p = or.pitcher();
            Line L = lineFor(p);
            L.outs++;                                // ⚠️ will undercount if DP only emits once
            if (or.outType() == OutType.STRIKEOUT) {
                L.so++;
            }
            return;
        }

        // RunScored: charge R (and ER) to current pitcher or to resolver if provided
        if (e instanceof RunScored rs) {
            Pitcher charged = null;

            charged = rs.pitcher();

            if (charged != null) {
                Line L = lineFor(charged);
                L.r++;
                // Without an error model, treat all runs as earned.
                L.er++;
            }
        }
    }

    /* ======================= OUTPUT ======================= */

    public String toTable() {
        List<Line> rows = new ArrayList<>(lines.values());
        rows.sort(Comparator.comparing(l -> l.name.toLowerCase(Locale.ROOT)));

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(
                "%-16s %3s %4s %3s %3s %3s %3s %3s %5s %6s %6s %6s%n",
                "Pitcher","BF","IP","H","R","ER","BB","SO","HR","ERA","WHIP","K/9"
        ));
        for (Line l : rows) {
            sb.append(String.format(
                    "%-16s %3d %4s %3d %3d %3d %3d %3d %5d %6s %6s %6s%n",
                    l.name, l.bf, l.ipDisplay(), l.h, l.r, l.er, l.bb, l.so, l.hr,
                    fmt(l.era()), fmt(l.whip()), fmt(l.kPer9())
            ));
        }
        return sb.toString();
    }

    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        // Header (matches your table order)
        sb.append(String.join(",",
                "Pitcher","BF","IP","H","R","ER","BB","SO","HR","ERA","WHIP","K/9"
        )).append("\n");

        var rows = new java.util.ArrayList<>(lines.values());
        rows.sort(java.util.Comparator.comparing(l -> l.name.toLowerCase(java.util.Locale.ROOT)));

        for (Line l : rows) {
            sb.append(Csv.esc(l.name)).append(",")
                    .append(l.bf).append(",")
                    .append(l.ipDisplay()).append(",")
                    .append(l.h).append(",")
                    .append(l.r).append(",")
                    .append(l.er).append(",")
                    .append(l.bb).append(",")
                    .append(l.so).append(",")
                    .append(l.hr).append(",")
                    .append(Csv.d2(l.era())).append(",")
                    .append(Csv.d2(l.whip())).append(",")
                    .append(Csv.d2(l.kPer9()))
                    .append("\n");
        }
        return sb.toString();
    }

    public void writeCsv(java.nio.file.Path path) {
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
        if (Double.isNaN(x) || Double.isInfinite(x)) return "  .---";
        return String.format(Locale.ROOT, "%1.2f", x);
    }

    /* ======================= DATA ======================= */

    public static final class Line {
        public final String name;

        // Counting
        public int bf;        // Batters Faced (from AtBatStarted)
        public int outs;      // Outs recorded while pitcher on mound (assumes 1 per OutRecorded)
        public int h;         // Hits allowed
        public int r;         // Runs allowed
        public int er;        // Earned runs allowed (== r here without errors)
        public int bb;        // Walks allowed
        public int so;        // Strikeouts
        public int hr;        // Home runs allowed
        public int tbAgainst; // Total bases allowed (optional, for Opp SLG)

        public Line(String name) { this.name = name; }

        // Derived
        public double ip() { return outs / 3.0; }                // innings as a number for math
        public String ipDisplay() {                               // innings as X.Y (Y=0,1,2)
            int whole = outs / 3;
            int rem = outs % 3;
            return whole + "." + rem;
        }
        public double era() {
            double ip = ip();
            return ip > 0 ? (er * 9.0) / ip : Double.NaN;
        }
        public double whip() {
            double ip = ip();
            return ip > 0 ? ( (double)(bb + h) / ip ) : Double.NaN;
        }
        public double kPer9() {
            double ip = ip();
            return ip > 0 ? ( so * 9.0 ) / ip : Double.NaN;
        }
    }
}
