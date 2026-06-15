package local.pk154938.game.model;

import local.pk154938.game.config.GameConstants;

/**
 * The player ship (rendered as a triangle). Holds HP, a fire cooldown and an
 * invulnerability (i-frame) timer. Movement is applied per tick from the input
 * direction; firing and damage are gated by their timers.
 */
public class Player extends Entity {

    private int hp = GameConstants.PLAYER_START_HP;
    private int fireCooldown = 0;
    private int invulnTicks = 0;

    public Player(double x, double y) {
        super(x, y, GameConstants.PLAYER_RADIUS);
    }

    /** Advances per-tick timers (call once per tick). */
    public void tickTimers() {
        if (fireCooldown > 0) fireCooldown--;
        if (invulnTicks > 0) invulnTicks--;
    }

    /** Moves by an input direction; each axis is -1, 0 or +1. */
    public void move(int dirX, int dirY) {
        double dx = dirX;
        double dy = dirY;
        if (dirX != 0 && dirY != 0) {
            double inv = 1.0 / Math.sqrt(2);
            dx *= inv;
            dy *= inv;
        }
        x = clamp(x + dx * GameConstants.PLAYER_SPEED,
                radius, GameConstants.VIRTUAL_WIDTH - radius);
        y = clamp(y + dy * GameConstants.PLAYER_SPEED,
                radius, GameConstants.VIRTUAL_HEIGHT - radius);
    }

    public boolean canFire() {
        return fireCooldown == 0;
    }

    /** Fires one bullet straight up and starts the cooldown. */
    public Bullet fire() {
        fireCooldown = GameConstants.PLAYER_FIRE_COOLDOWN_TICKS;
        return new Bullet(x, y - radius, 0, -GameConstants.PLAYER_BULLET_SPEED, true, false);
    }

    public boolean isInvulnerable() {
        return invulnTicks > 0;
    }

    /**
     * Removes 1 HP and starts i-frames; ignored while already invulnerable.
     * @return true if the hit actually applied (not absorbed by i-frames).
     */
    public boolean damage() {
        if (invulnTicks > 0) return false;
        hp--;
        invulnTicks = GameConstants.PLAYER_IFRAME_TICKS;
        return true;
    }

    /** Heals by {@code amount}, capped at the maximum HP. */
    public void heal(int amount) {
        hp = Math.min(GameConstants.PLAYER_MAX_HP, hp + amount);
    }

    public int getHp() { return hp; }
    public boolean isDead() { return hp <= 0; }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
