import java.awt.Color;
import java.awt.Graphics2D;

/** Small fast enemy released when a Splitter dies. */
public class Mini extends Enemy {
    public Mini(double x, double y, double tx, double ty, double hpScale) {
        super(x, y, tx, ty, 7 * hpScale, 65, 1, 3, 6);
    }

    @Override
    public String getTypeName() { return "Mini"; }

    @Override
    public Color getBodyColor() { return new Color(246, 150, 205); }

    @Override
    public void draw(Graphics2D g) {
        drawGlow(g);
        int r = getRadius();
        g.setColor(getBodyColor());
        g.fillOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
        g.setColor(new Color(100, 24, 66));
        g.drawOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
    }
}
