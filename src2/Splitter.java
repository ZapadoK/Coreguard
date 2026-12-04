import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;

/** When it dies it bursts into two fast Minis. */
public class Splitter extends Enemy {
    private final double hpScale;

    public Splitter(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 60 * hpScale, 34, 10, 12, 14);
        this.hpScale = hpScale;
    }

    /** Overrides onDeath(): spawns two Minis where it died. */
    @Override
    public List<Enemy> onDeath() {
        List<Enemy> kids = new ArrayList<>();
        kids.add(new Mini(getX() - 9, getY(), getTargetX(), getTargetY(), hpScale));
        kids.add(new Mini(getX() + 9, getY(), getTargetX(), getTargetY(), hpScale));
        return kids;
    }

    @Override
    public String getTypeName() { return "Splitter"; }

    @Override
    public Color getBodyColor() { return new Color(60, 205, 150); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        int r = getRadius();
        int x = (int) getX();
        int y = (int) getY();
        Polygon p = new Polygon(new int[]{x, x + r, x, x - r}, new int[]{y - r, y, y + r, y}, 4);
        g.setColor(getBodyColor());
        g.fillPolygon(p);
        g.setColor(new Color(15, 90, 60));
        g.drawLine(x - r / 2, y, x + r / 2, y);
        g.drawLine(x, y - r / 2, x, y + r / 2);
        g.setColor(new Color(200, 255, 230));
        g.drawPolygon(p);
        drawHealthBar(g);
    }
}
