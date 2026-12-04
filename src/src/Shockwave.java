import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The "Shatter Pulse": a ring that expands from the core and hits every enemy once. */
public class Shockwave extends GameObject {
    private static final double SPEED = 520;
    private double radius = 10;
    private final double maxRadius;
    private final double damage;
    private final Set<Enemy> alreadyHit = new HashSet<>();

    public Shockwave(double x, double y, double maxRadius, double damage) {
        super(x, y);
        this.maxRadius = maxRadius;
        this.damage = damage;
    }

    /** Damage every enemy the ring has reached (once each). */
    public void affect(List<Enemy> enemies) {
        for (Enemy e : enemies) {
            if (e.isAlive() && !alreadyHit.contains(e) && distanceTo(e) <= radius + e.getRadius()) {
                alreadyHit.add(e);
                e.takeDamage(damage);
            }
        }
    }

    @Override
    public void update(double dt) {
        radius += SPEED * dt;
        if (radius >= maxRadius) {
            kill();
        }
    }

    @Override
    public void draw(Graphics2D g) {
        float fade = (float) Math.max(0, 1 - radius / maxRadius);
        g.setStroke(new BasicStroke(5f));
        g.setColor(new Color(120, 230, 255, (int) (230 * fade)));
        int r = (int) radius;
        g.drawOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
        g.setStroke(new BasicStroke(1f));
    }
}
