package group13.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** The only place that knows the database address and login. */
public final class DatabaseConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/group13_ecommerce?useUnicode=true&characterEncoding=UTF-8&useSSL=false";
    private static final String USER = "myuser";
    private static final String PASSWORD = "1234";

    private DatabaseConnection() {}

    /**
     * Opens a new connection. The caller closes it (try-with-resources).
     *
     * @return an open connection
     * @throws SQLException if MySQL is down or the login is wrong
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
