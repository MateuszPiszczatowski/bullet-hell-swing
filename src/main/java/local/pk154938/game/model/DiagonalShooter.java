package local.pk154938.game.model;

import local.pk154938.game.config.GameConstants;

import java.util.Arrays;
import java.util.List;

/**
 * Star enemy. After entering it flies a figure-eight near the top edge and fires
 * two bullets diagonally (down-left and down-right) that bounce off the side
 * walls. Worth {@link GameConstants#SCORE_DIAGONAL}.
 */
public class DiagonalShooter extends Enemy {

    private final double centreX;
    private double t = 0;

    public DiagonalShooter(double startX) {
        super(clampCentre(startX), GameConstants.DIAGONAL_HOME_Y);
        this.centreX = clampCentre(startX);
    }

    private static double clampCentre(double x) {
        double min = GameConstants.DIAGONAL_AMPLITUDE_X + GameConstants.ENEMY_RADIUS;
        double max = GameConstants.VIRTUAL_WIDTH - GameConstants.DIAGONAL_AMPLITUDE_X
                - GameConstants.ENEMY_RADIUS;
        if (min > max) return GameConstants.VIRTUAL_WIDTH / 2.0; // amplitude too wide: fall back to centre
        return Math.max(min, Math.min(max, x));
    }

    @Override
    protected void move() {
        t += GameConstants.DIAGONAL_SPEED;
        x = centreX + GameConstants.DIAGONAL_AMPLITUDE_X * Math.sin(t);
        y = GameConstants.DIAGONAL_HOME_Y + GameConstants.DIAGONAL_AMPLITUDE_Y * Math.sin(2 * t);
    }

    @Override
    public List<Bullet> fire() {
        double d = GameConstants.ENEMY_BULLET_SPEED / Math.sqrt(2);
        return Arrays.asList(
                new Bullet(x, y + radius, -d, d, false, true),
                new Bullet(x, y + radius, d, d, false, true));
    }

    @Override
    public int scoreValue() {
        return GameConstants.SCORE_DIAGONAL;
    }
}
