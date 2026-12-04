import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Appears every 5th wave. Enrages (speeds up) below half health. */
public class Boss extends Enemy {
    public Boss(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 900 * hpScale, 20, 100, 60, 28);
    }

    @Override
    protected double getCurrentSpeed() {
        return getHpRatio() < 0.5 ? getBaseSpeed() * 1.8 : getBaseSpeed();
    }

    @Override
    public String getTypeName() { return "Boss"; }

    @Override
    public void draw(Graphics2D g) {
        int r = getRadius();
        double pulse = 1 + 0.08 * Math.sin(getAge() * 6);
        Polygon p = new Polygon();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + getAge() * 0.5;
            p.addPoint((int) (getX() + Math.cos(a) * r * pulse), (int) (getY() + Math.sin(a) * r * pulse));
        }
        boolean enraged = getHpRatio() < 0.5;
        g.setColor(enraged ? new Color(255, 60, 60) : new Color(170, 90, 230));
        g.fillPolygon(p);
        g.setColor(Color.WHITE);
        g.drawPolygon(p);
        drawHealthBar(g);
    }
}
