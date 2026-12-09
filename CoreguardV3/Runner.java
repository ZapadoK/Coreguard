import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Fast, fragile enemy that sprints in bursts. */
public class Runner extends Enemy {
    public Runner(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 16 * hpScale, 75, 6, 4, 8);
    }

    /** Overrides the speed: alternates between slow creeping and fast bursts. */
    @Override
    protected double getCurrentSpeed() {
        return getBaseSpeed() * (0.5 + 1.0 * Math.abs(Math.sin(getAge() * 2.5)));
    }

    @Override
    public String getTypeName() { return "Runner"; }

    @Override
    public Color getBodyColor() { return new Color(255, 182, 64); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        double h = getHeading();
        int r = getRadius() + 3;
        Polygon p = new Polygon();
        for (int i = 0; i < 3; i++) {
            double a = h + i * 2 * Math.PI / 3;
            p.addPoint((int) (getX() + Math.cos(a) * r), (int) (getY() + Math.sin(a) * r));
        }
        g.setColor(getBodyColor());
        g.fillPolygon(p);
        g.setColor(new Color(140, 80, 10));
        g.drawPolygon(p);
        drawHealthBar(g);
    }
}
