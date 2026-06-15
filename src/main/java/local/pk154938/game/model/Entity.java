package local.pk154938.game.model;

/**
 * Base of every moving thing in the play-field. Position is the centre point in
 * virtual coordinates; collisions use a simple bounding circle of {@link #radius}.
 */
public abstract class Entity {

    protected double x;
    protected double y;
    protected final double radius;
    protected boolean alive = true;

    protected Entity(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public boolean isAlive() { return alive; }
    public void kill() { alive = false; }

    /** Circle-vs-circle overlap test. */
    public boolean collidesWith(Entity other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double rr = radius + other.radius;
        return dx * dx + dy * dy <= rr * rr;
    }
}
