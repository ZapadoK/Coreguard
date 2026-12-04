import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/** Text that floats upward and fades, e.g. "+5" gold on a kill. */
public class FloatingText extends GameObject {
    private static final Font FONT = new Font("SansSerif", Font.BOLD, 14);
    private final String text;
    private final Color color;
    private double life = 0.9;

    public FloatingText(double x, double y, String text, Color color) {
        super(x, y);
        this.text = text;
        this.color = color;
    }

    @Override
    public void update(double dt) {
        setPosition(getX(), getY() - 34 * dt);
        life -= dt;
        if (life <= 0) kill();
    }

    @Override
    public void draw(Graphics2D g) {
        int a = (int) (255 * Math.min(1, life / 0.5));
        g.setFont(FONT);
        FontMetrics fm = g.getFontMetrics();
        int x = (int) getX() - fm.stringWidth(text) / 2;
        g.setColor(new Color(0, 0, 0, a / 2));
        g.drawString(text, x + 1, (int) getY() + 1);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        g.drawString(text, x, (int) getY());
    }
}
