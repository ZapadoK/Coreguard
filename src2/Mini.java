import java.awt.Color;
import java.awt.Graphics2D;

/** Small fast enemy released when a Splitter dies. */
public class Mini extends Enemy {
    public Mini(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 8 * hpScale, 70, 2, 3, 6);
    }

    @Override
    public String getTypeName() { return "Mini"; }

    @Override
    public Color getBodyColor() { return new Color(130, 240, 190); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        int r = getRadius();
        g.setColor(getBodyColor());
        g.fillOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
        g.setColor(new Color(15, 90, 60));
        g.drawOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
    }
}
