package local.pk154938.game.model;

import local.pk154938.game.config.GameConstants;

import java.util.List;

/**
 * Base enemy. Every enemy first <em>enters</em> by descending straight down to
 * its home height, then switches to its own {@link #move() movement pattern} and
 * stays on the field until killed. Firing cadence is scheduled by the engine via
 * {@link #shotTimer} (so the difficulty curve and randomisation stay in one
 * place); the concrete {@link #fire()} only produces the bullet pattern.
 */
public abstract class Enemy extends Entity {

    private boolean entering = true;
    private final double homeY;
    private int shotTimer = Integer.MAX_VALUE; // set by the engine on spawn

    protected Enemy(double startX, double homeY) {
        super(startX, -GameConstants.ENEMY_RADIUS, GameConstants.ENEMY_RADIUS);
        this.homeY = homeY;
    }

    public final void update() {
        if (entering) {
            y += GameConstants.ENEMY_ENTRY_SPEED;
            if (y >= homeY) {
                y = homeY;
                entering = false;
            }
        } else {
            move();
        }
    }

    public boolean isEntering() {
        return entering;
    }

    // ---- firing schedule (engine-managed) ----
    public void setShotTimer(int ticks) { this.shotTimer = ticks; }
    public void decShotTimer() { if (shotTimer > 0) shotTimer--; }
    public boolean isReadyToFire() { return !isEntering() && shotTimer <= 0; }

    // ---- per-type behaviour ----
    protected abstract void move();
    public abstract List<Bullet> fire();
    public abstract int scoreValue();
}
