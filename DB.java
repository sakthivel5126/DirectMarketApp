import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a connection using runtime configuration, never a checked-in password. */
public final class DB {
    private DB() {}

    public static Connection getConnection() throws SQLException {
        String url = envOrDefault("DIRECT_MARKET_DB_URL", "jdbc:mysql://127.0.0.1:3306/direct_market_app");
        String user = envOrDefault("DIRECT_MARKET_DB_USER", "direct_market_app");
        String password = System.getenv("DIRECT_MARKET_DB_PASSWORD");
        if (password == null || password.isEmpty()) {
            throw new SQLException("Set DIRECT_MARKET_DB_PASSWORD before using a database-backed screen.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
