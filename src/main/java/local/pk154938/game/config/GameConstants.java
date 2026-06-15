package local.pk154938.game.config;

/**
 * Central, tunable constants. All gameplay logic and rendering work in a fixed
 * "virtual" resolution; the {@code ui} layer scales that to the actual window
 * size while preserving the aspect ratio (letterboxing the remainder).
 */
public final class GameConstants {

    private GameConstants() {}

    public static final String TITLE = "Bullet Hell";

    /** Virtual play-field size (logical units). Window keeps this 3:4 ratio. */
    public static final int VIRTUAL_WIDTH = 600;
    public static final int VIRTUAL_HEIGHT = 800;

    /** Target frames/updates per second for the game loop. */
    public static final int FPS = 60;
}
