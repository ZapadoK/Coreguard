import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import javax.swing.JComponent;

/** The animated core on the Home screen: enemies drift in and get shot at the range ring. */
public class CorePreview extends JComponent {
    private static final int DOTS = 14;
    private double time = 0;
    private String stats = "";

    public CorePreview() {
        setPreferredSize(new Dimension(448, 206));
        setOpaque(false);
    }

    public void tick(double dt) {
        time += dt;
        repaint();
    }

    public void setStats(String text) { this.stats = text == null ? "" : text; }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int w = getWidth();
        int h = getHeight() - 26;
        int cx = w / 2;
        int cy = h / 2;
        int radius = Math.min(w, h) / 2 - 2;

        // concentric dark bands, like the battle arena
        for (int i = 5; i >= 1; i--) {
            int r = radius * i / 5;
            g.setColor(i % 2 == 0 ? new Color(17, 17, 22) : new Color(13, 13, 18));
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
            g.setColor(new Color(40, 40, 50));
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
        }

        // range ring
        int rr = (int) (radius * 0.50);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{9f, 7f}, (float) ((time * 14) % 16)));
        g.setColor(new Color(255, 176, 80, 150));
        g.drawOval(cx - rr, cy - rr, rr * 2, rr * 2);
        g.setStroke(new BasicStroke(1f));

        // enemies
        for (int i = 0; i < DOTS; i++) {
            double progress = (time * 0.13 + i / (double) DOTS) % 1.0;
            double angle = i * 2.399963;
            double r = radius * (1 - progress);
            if (r < rr) continue;
            int x = (int) (cx + Math.cos(angle) * r);
            int y = (int) (cy + Math.sin(angle) * r);
            g.setColor(new Color(235, 90, 70, 60));
            g.fillOval(x - 8, y - 8, 16, 16);
            g.setColor(new Color(240, 100, 76));
            g.fillOval(x - 3, y - 3, 6, 6);
            if (r < rr + radius * 0.16) {
                g.setColor(new Color(255, 228, 160, 160));
                g.drawLine(cx, cy, x, y);
            }
        }

        // core
        int glow = (int) (radius * 0.38);
        g.setPaint(new RadialGradientPaint(cx, cy, glow, new float[]{0f, 1f},
                new Color[]{new Color(255, 190, 90, 190), new Color(255, 170, 70, 0)}));
        g.fillOval(cx - glow, cy - glow, glow * 2, glow * 2);
        int cr = (int) (radius * 0.10);
        g.setColor(new Color(255, 230, 190));
        g.fillOval(cx - cr, cy - cr, cr * 2, cr * 2);
        g.setColor(Color.WHITE);
        g.drawOval(cx - cr, cy - cr, cr * 2, cr * 2);
        int hex = cr + 6;
        int[] hx = new int[6];
        int[] hy = new int[6];
        for (int i = 0; i < 6; i++) {
            double a = time * 0.7 + i * Math.PI / 3;
            hx[i] = (int) (cx + Math.cos(a) * hex);
            hy[i] = (int) (cy + Math.sin(a) * hex);
        }
        g.setColor(new Color(255, 225, 180, 150));
        g.drawPolygon(hx, hy, 6);

        // stats line
        g.setFont(Theme.MONO);
        g.setColor(Theme.MUTED);
        int sw = g.getFontMetrics().stringWidth(stats);
        g.drawString(stats, (w - sw) / 2, getHeight() - 8);
        g.dispose();
    }
}
