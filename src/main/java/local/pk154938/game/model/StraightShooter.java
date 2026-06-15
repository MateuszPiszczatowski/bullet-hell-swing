package local.pk154938.game.model;

import local.pk154938.game.config.GameConstants;

import java.util.Collections;
import java.util.List;

/**
 * Square enemy. After entering it patrols left–right at a fixed height and fires
 * a single bullet straight down. Worth {@link GameConstants#SCORE_STRAIGHT}.
 */
public class StraightShooter extends Enemy {

    private double vx;

    public StraightShooter(double startX) {
        super(startX, GameConstants.STRAIGHT_HOME_Y);
        this.vx = Math.random() < 0.5
                ? -GameConstants.STRAIGHT_PATROL_SPEED
                : GameConstants.STRAIGHT_PATROL_SPEED;
    }

    @Override
    protected void move() {
        x += vx;
        if (x < radius) {
            x = radius;
            vx = -vx;
        } else if (x > GameConstants.VIRTUAL_WIDTH - radius) {
            x = GameConstants.VIRTUAL_WIDTH - radius;
            vx = -vx;
        }
    }

    @Override
    public List<Bullet> fire() {
        return Collections.singletonList(
                new Bullet(x, y + radius, 0, GameConstants.ENEMY_BULLET_SPEED, false, false));
    }

    @Override
    public int scoreValue() {
        return GameConstants.SCORE_STRAIGHT;
    }
}
