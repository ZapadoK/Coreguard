import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** A small satellite that orbits the core and shoots on its own. */
public class Drone extends GameObject {
    public static final double ORBIT = 62;
    private final double centerX;
    private final double centerY;
    private int slot;
    private int total = 1;
    private double phase;
    private double cooldown;

    public Drone(double centerX, double centerY, int slot, int total) {
        super(centerX + ORBIT, centerY);
        this.centerX = centerX;
        this.centerY = centerY;
        this.slot = slot;
        this.total = Math.max(1, total);
    }

    /** Keeps the drones evenly spaced around the core. */
    public void setSlot(int slot, int total) {
        this.slot = slot;
        this.total = Math.max(1, total);
    }

    public boolean canFire() { return cooldown <= 0; }
    public void resetCooldown() { cooldown = 0.8; }

    @Override
    public void update(double dt) {
        phase += dt * 1.6;
        cooldown = Math.max(0, cooldown - dt);
        double a = phase + slot * 2 * Math.PI / total;
        setPosition(centerX + Math.cos(a) * ORBIT, centerY + Math.sin(a) * ORBIT);
    }

    @Override
    public void draw(Graphics2D g) {
        if (slot == 0) {
            g.setColor(new Color(255, 190, 110, 35));
            g.setStroke(new BasicStroke(1f));
            int r = (int) ORBIT;
            g.drawOval((int) centerX - r, (int) centerY - r, r * 2, r * 2);
        }
        int x = (int) getX();
        int y = (int) getY();
        g.setColor(new Color(255, 190, 110, 60));
        g.fillOval(x - 12, y - 12, 24, 24);
        Polygon p = new Polygon(new int[]{x, x + 7, x, x - 7}, new int[]{y - 8, y, y + 8, y}, 4);
        g.setColor(new Color(255, 215, 150));
        g.fillPolygon(p);
        g.setColor(Color.WHITE);
        g.drawPolygon(p);
    }
}
