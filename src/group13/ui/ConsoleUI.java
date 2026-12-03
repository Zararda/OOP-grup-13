package group13.ui;

import group13.model.User;
import java.util.Locale;

/** All colors and screen pieces live here. No other class writes raw ANSI codes. */
public final class ConsoleUI {
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";

    private ConsoleUI() {}

    /**
     * Prints the screen title with the user's name and role.
     *
     * @param user the logged-in user
     */
    public static void header(User user) {
        String line = "=".repeat(48);
        System.out.println(CYAN + line);
        System.out.println("  " + user.getName() + " " + user.getSurname() + "  [" + user.getRoleName() + "]");
        System.out.println(line + RESET);
    }

    /** @param msg text printed in green */
    public static void success(String msg) { System.out.println(GREEN + msg + RESET); }

    /** @param msg text printed in red */
    public static void error(String msg) { System.out.println(RED + msg + RESET); }

    /** @param msg text printed in yellow */
    public static void warn(String msg) { System.out.println(YELLOW + msg + RESET); }

    /**
     * Rating as stars, rounded to the nearest half, e.g. {@code ★★★★☆ 4.0 (11 değerlendirme)}.
     *
     * @param avg   raw average 0..5
     * @param count number of ratings
     * @return text to print
     */
    public static String stars(double avg, int count) {
        double rounded = Math.round(avg * 2) / 2.0;
        int full = (int) rounded;
        boolean half = rounded - full >= 0.5;
        String s = "★".repeat(full) + (half ? "½" : "") + "☆".repeat(5 - full - (half ? 1 : 0));
        return s + String.format(Locale.US, " %.1f (%d değerlendirme)", rounded, count);
    }
}
