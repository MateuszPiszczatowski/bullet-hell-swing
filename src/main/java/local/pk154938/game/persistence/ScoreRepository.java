package local.pk154938.game.persistence;

import local.pk154938.game.model.ScoreEntry;

import java.util.List;

/**
 * Port for leaderboard storage. Ordering is by score descending, then earlier
 * {@code achieved_at} first, then {@code id} (the confirmed tie-break). Ranks
 * reported on read are always the <em>global</em> position in the full board,
 * even when a code filter narrows the returned rows.
 */
public interface ScoreRepository {

    /** Persists a new score and returns its generated id. */
    long save(String code, int score);

    /** Number of rows matching the (optional) code filter; null/blank = all. */
    int count(String codeFilter);

    /**
     * One page of ranked rows. The filter (null/blank = all) narrows which rows
     * are returned, but each row's {@link ScoreEntry#getRank()} is its global
     * rank. {@code offset}/{@code limit} slice the (filtered) ordered list.
     */
    List<ScoreEntry> page(String codeFilter, int offset, int limit);

    /** Global 1-based rank of the entry with the given id (0 if not found). */
    int globalRankOf(long id);
}
