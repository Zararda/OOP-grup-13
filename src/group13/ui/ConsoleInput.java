package group13.ui;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** The only class that reads the keyboard. Bad input prints a message and asks again, never crashes. */
public final class ConsoleInput {
    private static final Scanner IN = new Scanner(System.in, StandardCharsets.UTF_8);

    private ConsoleInput() {}

    /**
     * @param prompt text shown before the cursor
     * @return the trimmed line the user typed
     */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!IN.hasNextLine()) { // Ctrl+Z / Ctrl+D closed the input
            ConsoleUI.warn("\nGiriş kapandı, çıkılıyor.");
            System.exit(0);
        }
        return IN.nextLine().trim();
    }

    /**
     * @param prompt text shown before the cursor
     * @param min    smallest accepted value
     * @param max    largest accepted value
     * @return an integer between min and max
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(readLine(prompt));
                if (v >= min && v <= max) return v;
                ConsoleUI.error(min + " ile " + max + " arasında bir sayı girin.");
            } catch (NumberFormatException e) {
                ConsoleUI.error("Geçerli bir tam sayı girin.");
            }
        }
    }

    /**
     * Accepts a comma or a dot as the decimal mark.
     *
     * @param prompt text shown before the cursor
     * @param min    smallest accepted value
     * @return a finite number that is at least min
     */
    public static double readDouble(String prompt, double min) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt).replace(',', '.'));
                if (Double.isFinite(v) && v >= min) return v;
                ConsoleUI.error("En az " + min + " olan bir sayı girin.");
            } catch (NumberFormatException e) {
                ConsoleUI.error("Geçerli bir sayı girin (örn. 12.50).");
            }
        }
    }

    /**
     * @param prompt text shown before the cursor
     * @return true for e/y, false for h/n
     */
    public static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (e/h): ").toLowerCase();
            if (s.equals("e") || s.equals("y")) return true;
            if (s.equals("h") || s.equals("n")) return false;
            ConsoleUI.error("Lütfen e veya h yazın.");
        }
    }
}
