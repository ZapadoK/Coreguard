import java.awt.Graphics2D;

/**
 * Abstract base class of everything that lives in the game world.
 * Every subclass MUST define how it updates and how it is drawn.
 */
public abstract class GameObject {
    private double x;
    private double y;
    private boolean alive = true;

    protected GameObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public boolean isAlive() { return alive; }

    public void kill() { alive = false; }

    /** Distance from this object to a point. */
    public double distanceTo(double otherX, double otherY) {
        return Math.hypot(otherX - x, otherY - y);
    }

    /** Overloaded: distance from this object to another object. */
    public double distanceTo(GameObject other) {
        return distanceTo(other.getX(), other.getY());
    }

    /** Move the object forward in time by dt seconds. */
    public abstract void update(double dt);

    /** Paint the object. */
    public abstract void draw(Graphics2D g);
}
