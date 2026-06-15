package local.pk154938.game.model;

import local.pk154938.game.config.GameConstants;

/**
 * A projectile. Behaviour is parameterised rather than subclassed: player shots
 * travel up and despawn at the top; enemy shots travel down and despawn at the
 * bottom; diagonal enemy shots additionally {@link #bounceOffWalls} off the
 * left/right edges (they only ever move downward, so they still exit the bottom).
 */
public class Bullet extends Entity {

    private double vx;
    private final double vy;
    private final boolean fromPlayer;
    private final boolean bounceOffWalls;

    public Bullet(double x, double y, double vx, double vy,
                  boolean fromPlayer, boolean bounceOffWalls) {
        super(x, y, GameConstants.BULLET_RADIUS);
        this.vx = vx;
        this.vy = vy;
        this.fromPlayer = fromPlayer;
        this.bounceOffWalls = bounceOffWalls;
    }

    public boolean isFromPlayer() { return fromPlayer; }

    public void update() {
        x += vx;
        y += vy;

        if (bounceOffWalls) {
            if (x < radius) {
                x = radius;
                vx = -vx;
            } else if (x > GameConstants.VIRTUAL_WIDTH - radius) {
                x = GameConstants.VIRTUAL_WIDTH - radius;
                vx = -vx;
            }
        }

        if (y < -radius || y > GameConstants.VIRTUAL_HEIGHT + radius) {
            alive = false;
        }
    }
}
