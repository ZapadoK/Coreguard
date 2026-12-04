import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Slow, heavily armored enemy. */
public class Tank extends Enemy {
    private static final double ARMOR = 0.75; // takes only 75% of damage

    public Tank(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 120 * hpScale, 26, 15, 20, 16);
    }

    /** Overrides damage handling: armor reduces every hit. */
    @Override
    public void takeDamage(double amount) {
        super.takeDamage(amount * ARMOR);
    }

    @Override
    public String getTypeName() { return "Tank"; }

    @Override
    public Color getBodyColor() { return new Color(110, 125, 160); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        int r = getRadius();
        Polygon p = new Polygon();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + getHeading();
            p.addPoint((int) (getX() + Math.cos(a) * r), (int) (getY() + Math.sin(a) * r));
        }
        g.setColor(getBodyColor());
        g.fillPolygon(p);
        Polygon inner = new Polygon();
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + getHeading();
            inner.addPoint((int) (getX() + Math.cos(a) * r * 0.55), (int) (getY() + Math.sin(a) * r * 0.55));
        }
        g.setColor(new Color(70, 80, 110));
        g.fillPolygon(inner);
        g.setColor(new Color(210, 220, 240));
        g.drawPolygon(p);
        drawHealthBar(g);
    }
}
