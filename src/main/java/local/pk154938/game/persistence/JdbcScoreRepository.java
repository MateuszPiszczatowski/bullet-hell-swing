package local.pk154938.game.persistence;

import local.pk154938.game.model.ScoreEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * {@link ScoreRepository} backed by the MySQL {@code scores} table.
 * Global rank is computed in SQL as one plus the number of strictly-better
 * rows, where "better" follows the confirmed ordering: higher score, then
 * earlier {@code achieved_at}, then lower {@code id}.
 */
public class JdbcScoreRepository implements ScoreRepository {

    /** Counts rows in alias {@code b} that rank strictly above row {@code s}. */
    private static final String BETTER_THAN_S =
            "SELECT COUNT(*) FROM scores b WHERE " +
            "  b.score > s.score " +
            "  OR (b.score = s.score AND b.achieved_at < s.achieved_at) " +
            "  OR (b.score = s.score AND b.achieved_at = s.achieved_at AND b.id < s.id)";

    private final Connection connection;

    public JdbcScoreRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public long save(String code, int score) {
        String sql = "INSERT INTO scores (code, score, achieved_at) VALUES (?, ?, ?)";
        try (PreparedStatement stmt =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, code);
            stmt.setInt(2, score);
            stmt.setObject(3, LocalDateTime.now());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new SQLException("Nie zwrócono wygenerowanego ID wyniku.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Błąd zapisu wyniku: " + e.getMessage(), e);
        }
    }

    @Override
    public int count(String codeFilter) {
        boolean filtered = isFiltered(codeFilter);
        String sql = "SELECT COUNT(*) FROM scores"
                + (filtered ? " WHERE UPPER(code) LIKE ?" : "");
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            if (filtered) stmt.setString(1, likePattern(codeFilter));
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Błąd zliczania wyników: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ScoreEntry> page(String codeFilter, int offset, int limit) {
        boolean filtered = isFiltered(codeFilter);
        String sql = "SELECT s.id, s.code, s.score, s.achieved_at, "
                + "(" + BETTER_THAN_S + ") + 1 AS rnk "
                + "FROM scores s "
                + (filtered ? "WHERE UPPER(s.code) LIKE ? " : "")
                + "ORDER BY s.score DESC, s.achieved_at ASC, s.id ASC "
                + "LIMIT ? OFFSET ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            int i = 1;
            if (filtered) stmt.setString(i++, likePattern(codeFilter));
            stmt.setInt(i++, Math.max(0, limit));
            stmt.setInt(i, Math.max(0, offset));
            try (ResultSet rs = stmt.executeQuery()) {
                List<ScoreEntry> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new ScoreEntry(
                            rs.getInt("rnk"),
                            rs.getLong("id"),
                            rs.getString("code"),
                            rs.getInt("score"),
                            rs.getObject("achieved_at", LocalDateTime.class)));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Błąd odczytu wyników: " + e.getMessage(), e);
        }
    }

    @Override
    public int globalRankOf(long id) {
        String sql = "SELECT (" + BETTER_THAN_S + ") + 1 AS rnk "
                + "FROM scores s WHERE s.id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("rnk") : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Błąd ustalania pozycji wyniku: " + e.getMessage(), e);
        }
    }

    private static boolean isFiltered(String codeFilter) {
        return codeFilter != null && !codeFilter.trim().isEmpty();
    }

    private static String likePattern(String codeFilter) {
        return "%" + codeFilter.trim().toUpperCase() + "%";
    }
}
