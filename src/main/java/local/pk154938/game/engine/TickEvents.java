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
    public int enemiesDestroyed;

    void reset() {
        playerFired = false;
        playerHit = false;
        playerDestroyed = false;
        specialUsed = false;
        enemiesDestroyed = 0;
    }
}
