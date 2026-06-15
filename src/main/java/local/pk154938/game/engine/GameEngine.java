package local.pk154938.game.engine;

import local.pk154938.game.model.Bullet;
import local.pk154938.game.model.DiagonalShooter;
import local.pk154938.game.model.Enemy;
import local.pk154938.game.model.Player;
import local.pk154938.game.model.StraightShooter;

import java.util.Random;

import static local.pk154938.game.config.GameConstants.*;

/**
 * The simulation. One {@code tick(InputState)} advances the run by one frame:
 * player movement & firing, enemy movement & scheduled firing, spawning,
 * collisions, scoring (with HP heals every {@link
 * local.pk154938.game.config.GameConstants#HP_HEAL_EVERY_POINTS} points) and the
 * lose check. Pure logic — no Swing.
 */
public class GameEngine {

    private final GameState state;
    private final Random rnd = new Random();
    private final TickEvents events = new TickEvents();

    private int straightSpawnTimer;
    private int diagonalSpawnTimer;
    private int healsGranted = 0;
    private int specialThresholds = 0;

    public GameEngine() {
        Player player = new Player(VIRTUAL_WIDTH / 2.0, VIRTUAL_HEIGHT - 80);
        this.state = new GameState(player);
        this.straightSpawnTimer = intervalTicks(STRAIGHT_SPAWN_BASE_MS, STRAIGHT_SPAWN_FLOOR_MS);
        this.diagonalSpawnTimer = intervalTicks(DIAGONAL_SPAWN_BASE_MS, DIAGONAL_SPAWN_FLOOR_MS);
    }

    public GameState getState() {
        return state;
    }

    /** Events from the most recent {@link #tick} (for the UI's sound effects). */
    public TickEvents events() {
        return events;
    }

    public void tick(InputState in) {
        if (state.gameOver) return;
        events.reset();
        state.elapsedTicks++;

        if (in.special) {
            in.special = false;
            if (state.specialAvailable) useSpecial();
        }

        Player player = state.player;
        player.tickTimers();
        player.move(in.dirX(), in.dirY());
        if (in.firing && player.canFire() && state.bullets.size() < MAX_BULLETS) {
            state.bullets.add(player.fire());
            events.playerFired = true;
        }

        for (Bullet b : state.bullets) {
            b.update();
        }
        for (Enemy e : state.enemies) {
            e.update();
            e.decShotTimer();
            if (e.isReadyToFire() && state.bullets.size() < MAX_BULLETS) {
                state.bullets.addAll(e.fire());
                e.setShotTimer(intervalTicks(ENEMY_SHOT_BASE_MS, ENEMY_SHOT_FLOOR_MS));
            }
        }

        if (--straightSpawnTimer <= 0) {
            if (state.enemies.size() < MAX_ENEMIES) spawn(new StraightShooter(randomSpawnX()));
            straightSpawnTimer = intervalTicks(STRAIGHT_SPAWN_BASE_MS, STRAIGHT_SPAWN_FLOOR_MS);
        }
        if (--diagonalSpawnTimer <= 0) {
            if (state.enemies.size() < MAX_ENEMIES) spawn(new DiagonalShooter(randomSpawnX()));
            diagonalSpawnTimer = intervalTicks(DIAGONAL_SPAWN_BASE_MS, DIAGONAL_SPAWN_FLOOR_MS);
        }

        handleCollisions();

        state.bullets.removeIf(b -> !b.isAlive());
        state.enemies.removeIf(e -> !e.isAlive());

        if (player.isDead()) {
            state.gameOver = true;
            events.playerDestroyed = true;
        }
    }

    private void spawn(Enemy enemy) {
        enemy.setShotTimer(intervalTicks(ENEMY_SHOT_BASE_MS, ENEMY_SHOT_FLOOR_MS));
        state.enemies.add(enemy);
    }

    private double randomSpawnX() {
        return ENEMY_RADIUS + rnd.nextDouble() * (VIRTUAL_WIDTH - 2 * ENEMY_RADIUS);
    }

    private void handleCollisions() {
        Player player = state.player;

        for (Bullet b : state.bullets) {
            if (!b.isAlive()) continue;
            if (b.isFromPlayer()) {
                for (Enemy e : state.enemies) {
                    if (e.isAlive() && b.collidesWith(e)) {
                        e.kill();
                        b.kill();
                        addScore(e.scoreValue());
                        break;
                    }
                }
            } else if (b.collidesWith(player)) {
                if (player.damage()) events.playerHit = true;
                b.kill();
            }
        }

        // Enemy bodies damage the player (i-frames prevent multi-hits).
        for (Enemy e : state.enemies) {
            if (e.isAlive() && e.collidesWith(player) && player.damage()) {
                events.playerHit = true;
            }
        }
    }

    private void addScore(int points) {
        events.enemiesDestroyed++;
        state.score += points;

        int heals = state.score / HP_HEAL_EVERY_POINTS;
        while (healsGranted < heals) {
            state.player.heal(1);
            healsGranted++;
            events.playerHealed = true;
        }

        // One special charge per threshold crossed; capped at a single held use.
        int specials = state.score / SPECIAL_EVERY_POINTS;
        if (specials > specialThresholds) {
            specialThresholds = specials;
            if (!state.specialAvailable) events.specialGained = true;
            state.specialAvailable = true;
        }
    }

    /** Clears all enemies (for 1/10 score each) and all bullets; flashes the screen. */
    private void useSpecial() {
        state.specialAvailable = false;
        events.specialUsed = true;
        for (Enemy e : state.enemies) {
            if (e.isAlive()) {
                e.kill();
                addScore(e.scoreValue() / SPECIAL_SCORE_DIVISOR);
            }
        }
        state.enemies.removeIf(e -> !e.isAlive());
        state.bullets.clear();
    }

    /** Current interval (in ticks): linear base→floor over the ramp, ±20% random. */
    private int intervalTicks(double baseMs, double floorMs) {
        double seconds = state.elapsedTicks / (double) FPS;
        double factor = Math.max(0, 1 - seconds / DIFFICULTY_RAMP_SECONDS);
        double ms = floorMs + (baseMs - floorMs) * factor;
        ms *= INTERVAL_RANDOM_MIN + rnd.nextDouble() * (INTERVAL_RANDOM_MAX - INTERVAL_RANDOM_MIN);
        return Math.max(1, (int) Math.round(ms * FPS / 1000.0));
    }
}
