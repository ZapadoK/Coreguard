import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/** A small progress bar with a caption on the left and right above it. */
public class MeterBar extends JComponent {
    private double value;
    private Color fill = Theme.AMBER;
    private String left = "";
    private String right = "";

    public MeterBar() {
        setPreferredSize(new Dimension(100, 34));
        setOpaque(false);
    }

    public void setState(double value, Color fill, String left, String right) {
        this.value = Math.max(0, Math.min(1, value));
        this.fill = fill;
        this.left = left == null ? "" : left;
        this.right = right == null ? "" : right;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int w = getWidth();
        g.setFont(Theme.MONO);
        g.setColor(Theme.MUTED);
        g.drawString(left, 0, 12);
        g.setColor(Theme.TEXT);
        g.drawString(right, w - g.getFontMetrics().stringWidth(right), 12);

        int y = 20;
        int h = 10;
        g.setColor(Theme.SURFACE2);
        g.fillRoundRect(0, y, w, h, h, h);
        int fw = (int) Math.round(w * value);
        if (fw > 0) {
            g.setColor(fill);
            g.fillRoundRect(0, y, Math.max(h, fw), h, h, h);
        }
        g.dispose();
    }
}
