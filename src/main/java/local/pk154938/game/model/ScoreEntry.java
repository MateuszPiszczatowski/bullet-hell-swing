package local.pk154938.game.model;

import java.time.LocalDateTime;

/**
 * One leaderboard row. {@code rank} is the 1-based global position in the full
 * leaderboard (set by the repository when rows are read for display; it is
 * {@code 0} for an entry that has not been ranked, e.g. before saving).
 */
public class ScoreEntry {

    private final int rank;
    private final long id;
    private final String code;
    private final int score;
    private final LocalDateTime achievedAt;

    public ScoreEntry(int rank, long id, String code, int score, LocalDateTime achievedAt) {
        this.rank = rank;
        this.id = id;
        this.code = code;
        this.score = score;
        this.achievedAt = achievedAt;
    }

    public int getRank() { return rank; }
    public long getId() { return id; }
    public String getCode() { return code; }
    public int getScore() { return score; }
    public LocalDateTime getAchievedAt() { return achievedAt; }
}
