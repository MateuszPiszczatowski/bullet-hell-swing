package local.pk154938.game.engine;

import local.pk154938.game.config.GameConstants;
import local.pk154938.game.model.Bullet;
import local.pk154938.game.model.Enemy;
import local.pk154938.game.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutable snapshot of a single run: the player, the live enemies and bullets,
 * the score and elapsed time. The {@link GameEngine} (same package) mutates the
 * fields directly; the UI reads via the public getters. Everything runs on the
 * EDT, so the live lists can be iterated for rendering without copying.
 */
public class GameState {

    final Player player;
    final List<Enemy> enemies = new ArrayList<>();
    final List<Bullet> bullets = new ArrayList<>();
    int score = 0;
    long elapsedTicks = 0;
    boolean gameOver = false;
    boolean specialAvailable = false;

    GameState(Player player) {
        this.player = player;
    }

    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public List<Bullet> getBullets() { return bullets; }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
    public boolean isSpecialAvailable() { return specialAvailable; }

    public int getElapsedSeconds() {
        return (int) (elapsedTicks / GameConstants.FPS);
    }

    /** Score plus the survival-time bonus — but only if the player scored. */
    public int getFinalScore() {
        return score > 0 ? score + getElapsedSeconds() : score;
    }
}
