package game;

import java.util.Locale;

public final class Csv {
    private Csv() {}

    /** Escape a CSV field per RFC 4180 (wrap in quotes if needed, double-up inner quotes). */
    public static String esc(String s) {
        if (s == null) return "";
        boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        if (!needQuotes) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /** Format a double with dot-decimal regardless of system locale. */
    public static String d3(double x) {
        return Double.isNaN(x) ? "" : String.format(Locale.ROOT, "%.3f", x);
    }
    public static String d2(double x) {
        return Double.isNaN(x) ? "" : String.format(Locale.ROOT, "%.2f", x);
    }
}