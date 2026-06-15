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

    // ---- Player ----
    public static final double PLAYER_RADIUS = 14;
    public static final double PLAYER_SPEED = 5;          // px per tick
    public static final int PLAYER_START_HP = 3;
    public static final int PLAYER_MAX_HP = 10;
    public static final int HP_HEAL_EVERY_POINTS = 1000;  // +1 HP per this many points
    public static final int PLAYER_FIRE_COOLDOWN_TICKS = 9;   // ~150 ms at 60 FPS
    public static final int PLAYER_IFRAME_TICKS = 72;         // ~1.2 s invulnerability

    // ---- Bullets ----
    public static final double BULLET_RADIUS = 4;
    public static final double PLAYER_BULLET_SPEED = 10;  // px per tick (upward)
    public static final double ENEMY_BULLET_SPEED = 5;    // px per tick

    // ---- Enemies ----
    public static final double ENEMY_RADIUS = 16;
    public static final double ENEMY_ENTRY_SPEED = 3;     // descend speed until in position
    public static final double STRAIGHT_PATROL_SPEED = 2.5;   // left-right speed
    public static final double STRAIGHT_HOME_Y = 120;     // patrol height
    public static final double DIAGONAL_AMPLITUDE_X = 180; // figure-eight half-width
    public static final double DIAGONAL_AMPLITUDE_Y = 50;  // figure-eight half-height
    public static final double DIAGONAL_HOME_Y = 90;       // figure-eight centre height
    public static final double DIAGONAL_SPEED = 0.03;      // radians per tick

    // ---- Scoring ----
    public static final int SCORE_STRAIGHT = 50;
    public static final int SCORE_DIAGONAL = 150;
}
