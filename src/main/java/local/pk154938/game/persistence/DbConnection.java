package local.pk154938.game.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the single JDBC connection used for the leaderboard. Reads connection
 * parameters from environment variables (with local-MySQL defaults) and creates
 * the {@code scores} table on demand. The database itself is auto-created via
 * {@code createDatabaseIfNotExist=true}.
 *
 * <p>Env vars (all optional): {@code APP_DB_HOST} (localhost),
 * {@code APP_DB_PORT} (3306), {@code APP_DB_NAME} (arcade),
 * {@code APP_DB_USER} (root), {@code APP_DB_PASS} (empty).
 */
public class DbConnection {

    private static final String SCORES_SQL =
            "CREATE TABLE IF NOT EXISTS scores (" +
            "  id           INT AUTO_INCREMENT PRIMARY KEY," +
            "  code         CHAR(8)  NOT NULL," +
            "  score        INT      NOT NULL," +
            "  achieved_at  DATETIME NOT NULL" +
            ") CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";

    private final Connection connection;

    public DbConnection() throws SQLException {
        String host = envOr("APP_DB_HOST", "localhost");
        String port = envOr("APP_DB_PORT", "3306");
        String name = envOr("APP_DB_NAME", "arcade");
        String user = envOr("APP_DB_USER", "root");
        String pass = envOr("APP_DB_PASS", "");

        String url = "jdbc:mysql://" + host + ":" + port + "/" + name
                + "?useUnicode=true&characterEncoding=utf8"
                + "&useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC"
                + "&createDatabaseIfNotExist=true";

        this.connection = DriverManager.getConnection(url, user, pass);
    }

    public void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(SCORES_SQL);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {
            // best-effort on shutdown
        }
    }

    private static String envOr(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? def : v;
    }
}
