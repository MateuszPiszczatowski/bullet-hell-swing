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

    /**
     * Logical simulation rate used for all timing maths (tick-count constants,
     * ms→ticks conversions, the difficulty ramp, the on-screen clock). Kept at 60
     * so the gameplay stays tuned as before.
     */
    public static final int FPS = 60;

    /**
     * Actual game-loop / render rate. The Swing Timer fires this many times per
     * second. Running the 60-tuned simulation at 30 updates/s makes the whole game
     * advance at roughly half wall-clock speed (a deliberate ~2× slow-mo) while
     * rendering fewer frames.
     */
    public static final int RENDER_FPS = 30;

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

    // ---- Special ability ----
    public static final int SPECIAL_EVERY_POINTS = 2200; // one charge per this many points (max 1 held)
    public static final int SPECIAL_SCORE_DIVISOR = 10;    // special kills award only 1/10 of the score

    // ---- Spawning & difficulty ----
    // Each interval = floor + (base − floor)·factor, factor = 1 → 0 over the ramp,
    // then multiplied by a random ±20% band. Difficulty ramps fast for demos.
    public static final double STRAIGHT_SPAWN_BASE_MS = 1500;
    public static final double STRAIGHT_SPAWN_FLOOR_MS = 300;
    public static final double DIAGONAL_SPAWN_BASE_MS = 3000;
    public static final double DIAGONAL_SPAWN_FLOOR_MS = 700;
    public static final double ENEMY_SHOT_BASE_MS = 1800;
    public static final double ENEMY_SHOT_FLOOR_MS = 500;
    public static final double DIFFICULTY_RAMP_SECONDS = 60; // time to reach the floors
    public static final double INTERVAL_RANDOM_MIN = 0.80;
    public static final double INTERVAL_RANDOM_MAX = 1.20;

    // ---- On-screen caps ----
    public static final int MAX_ENEMIES = 12;
    public static final int MAX_BULLETS = 200;
}
