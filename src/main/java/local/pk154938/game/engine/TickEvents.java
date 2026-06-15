package local.pk154938.game.engine;

/**
 * Notable things that happened during a single {@link GameEngine#tick} — read
 * by the UI to drive sound effects, so the engine itself stays free of any
 * audio (or Swing) dependency.
 */
public class TickEvents {

    public boolean playerFired;
    public boolean playerHit;
    public boolean playerDestroyed;
    public boolean specialUsed;
    public boolean playerHealed;   // gained an extra HP at a points threshold
    public boolean specialGained;  // a special charge just became available
    public int enemiesDestroyed;

    void reset() {
        playerFired = false;
        playerHit = false;
        playerDestroyed = false;
        specialUsed = false;
        playerHealed = false;
        specialGained = false;
        enemiesDestroyed = 0;
    }
}
