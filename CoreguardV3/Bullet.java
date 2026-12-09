import java.awt.Color;
import java.awt.Graphics2D;

/** Homing shot. Critical shots are bigger and orange. */
public class Bullet extends GameObject {
    private static final double SPEED = 650;
    private final Enemy target;
    private final double damage;
    private final boolean crit;
    private double lastX;
    private double lastY;

    public Bullet(double x, double y, Enemy target, double damage, boolean crit) {
        super(x, y);
        this.target = target;
        this.damage = damage;
        this.crit = crit;
        this.lastX = x;
        this.lastY = y;
    }

    @Override
    public void update(double dt) {
        if (!target.isAlive()) {
            kill();
            return;
        }
        lastX = getX();
        lastY = getY();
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
        Color c = crit ? new Color(255, 120, 60) : new Color(255, 228, 160);
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
        g.drawLine((int) lastX, (int) lastY, (int) getX(), (int) getY());
        int s = crit ? 8 : 6;
        g.setColor(c);
        g.fillOval((int) getX() - s / 2, (int) getY() - s / 2, s, s);
    }
}
