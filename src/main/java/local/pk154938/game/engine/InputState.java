package local.pk154938.game.engine;

/**
 * Mutable snapshot of which controls are currently held. Set by the UI layer
 * (key events) and read by the engine each tick. Lives on the EDT, so no
 * synchronisation is needed.
 */
public class InputState {

    public boolean up;
    public boolean down;
    public boolean left;
    public boolean right;
    public boolean firing;
    public boolean special; // one-shot: set on key press, consumed by the engine

    public int dirX() {
        return (right ? 1 : 0) - (left ? 1 : 0);
    }

    public int dirY() {
        return (down ? 1 : 0) - (up ? 1 : 0);
    }

    public void clear() {
        up = down = left = right = firing = special = false;
    }
}
