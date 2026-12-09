import java.awt.Color;
import java.awt.Graphics2D;

/** Basic, medium-speed enemy. */
public class Grunt extends Enemy {
    public Grunt(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 28 * hpScale, 40, 4, 7, 11);
    }

    @Override
    public String getTypeName() { return "Grunt"; }

    @Override
    public Color getBodyColor() { return new Color(228, 88, 72); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        int r = getRadius();
        int cx = (int) getX();
        int cy = (int) getY();
        g.setColor(getBodyColor());
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(new Color(255, 190, 170));
        g.fillOval(cx - r / 2, cy - r / 2 - 2, r / 2, r / 2);
        g.setColor(new Color(110, 28, 24));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        drawHealthBar(g);
    }
}
