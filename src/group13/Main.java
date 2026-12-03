package group13;

import group13.model.Customer;
import group13.ui.ConsoleUI;
import group13.util.DatabaseConnection;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

/** Entry point. For now only a smoke test; Kişi 4 replaces it with the real login and main menu. */
public class Main {

    /** @param args unused */
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        ConsoleUI.header(new Customer(0, "demo", "Göktuğ", "Ateş"));
        System.out.println(ConsoleUI.stars(3.91, 11));
        try (Connection c = DatabaseConnection.getConnection()) {
            ConsoleUI.success("Veritabanı bağlantısı tamam.");
        } catch (SQLException e) {
            ConsoleUI.error("Veritabanına bağlanılamadı: " + e.getMessage());
        }
    }
}
