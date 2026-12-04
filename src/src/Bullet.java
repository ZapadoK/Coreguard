import java.awt.Color;
import java.awt.Graphics2D;

/** Homing shot fired by the core. */
public class Bullet extends GameObject {
    private static final double SPEED = 650;
    private final Enemy target;
    private final double damage;

    public Bullet(double x, double y, Enemy target, double damage) {
        super(x, y);
        this.target = target;
        this.damage = damage;
    }

    @Override
    public void update(double dt) {
        if (!target.isAlive()) {
            kill();
            return;
        }
        double dx = target.getX() - getX();
        double dy = target.getY() - getY();
        double dist = Math.hypot(dx, dy);
        double step = SPEED * dt;
        if (dist <= step + target.getRadius()) {
            target.takeDamage(damage);
            kill();
        } else {
            setPosition(getX() + dx / dist * step, getY() + dy / dist * step);
        }
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(new Color(255, 245, 150));
        g.fillOval((int) getX() - 3, (int) getY() - 3, 6, 6);
    }
}
