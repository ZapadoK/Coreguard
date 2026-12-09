import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Slow, heavily armored enemy. */
public class Tank extends Enemy {
    private static final double ARMOR = 0.75; // takes only 75% of damage

    public Tank(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 100 * hpScale, 24, 12, 16, 16);
    }

    /** Overrides damage handling: armor reduces every hit. */
    @Override
    public void takeDamage(double amount) {
        super.takeDamage(amount * ARMOR);
    }

    @Override
    public String getTypeName() { return "Tank"; }

    @Override
    public Color getBodyColor() { return new Color(150, 154, 176); }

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
        g.setColor(new Color(88, 90, 112));
        g.fillPolygon(inner);
        g.setColor(new Color(225, 226, 238));
        g.drawPolygon(p);
        drawHealthBar(g);
    }
}
