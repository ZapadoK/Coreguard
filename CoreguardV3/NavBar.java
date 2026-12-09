import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;

/** Bottom tab bar: HOME, BUILD, CODEX, RANKS, SETTINGS. Icons are drawn with Java2D. */
public class NavBar extends JPanel {
    private static final String[] KEYS = {Navigator.HOME, Navigator.BUILD, Navigator.CODEX, Navigator.RANKS, Navigator.SETTINGS};
    private static final String[] LABELS = {"HOME", "BUILD", "CODEX", "RANKS", "SETTINGS"};

    private String selected = Navigator.HOME;

    public NavBar(Consumer<String> onSelect) {
        setPreferredSize(new Dimension(480, 64));
        setBackground(Theme.BG);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int i = (int) ((e.getX() - 6) / (double) tileWidth());
                if (i >= 0 && i < KEYS.length) onSelect.accept(KEYS[i]);
            }
        });
    }

    private int tileWidth() { return (getWidth() - 12) / KEYS.length; }

    public void setSelected(String key) {
        selected = key;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int tw = tileWidth();
        for (int i = 0; i < KEYS.length; i++) {
            boolean on = KEYS[i].equals(selected);
            int x = 6 + i * tw + 3;
            int w = tw - 6;
            g.setColor(on ? Theme.ACCENT : Theme.SURFACE);
            g.fillRoundRect(x, 6, w, 52, 12, 12);
            g.setColor(on ? Theme.alpha(Color.WHITE, 60) : Theme.BORDER);
            g.drawRoundRect(x, 6, w, 52, 12, 12);
            Color ic = on ? Color.WHITE : Theme.MUTED;
            drawIcon(g, i, x + w / 2, 27, ic);
            g.setFont(Theme.MONO);
            g.setColor(ic);
            int sw = g.getFontMetrics().stringWidth(LABELS[i]);
            g.drawString(LABELS[i], x + (w - sw) / 2, 52);
        }
        g.dispose();
    }

    private void drawIcon(Graphics2D g, int index, int cx, int cy, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (index) {
            case 0: // house
                g.drawPolyline(new int[]{cx - 9, cx, cx + 9}, new int[]{cy, cy - 9, cy}, 3);
                g.drawRect(cx - 6, cy, 12, 9);
                break;
            case 1: // hammer
                g.rotate(-Math.PI / 4, cx, cy);
                g.drawLine(cx, cy - 2, cx, cy + 11);
                g.fillRect(cx - 7, cy - 9, 14, 7);
                g.rotate(Math.PI / 4, cx, cy);
                break;
            case 2: // book
                g.drawRect(cx - 10, cy - 8, 9, 16);
                g.drawRect(cx + 1, cy - 8, 9, 16);
                g.drawLine(cx - 8, cy - 3, cx - 3, cy - 3);
                g.drawLine(cx + 3, cy - 3, cx + 8, cy - 3);
                break;
            case 3: // podium bars
                g.fillRect(cx - 11, cy, 6, 9);
                g.fillRect(cx - 3, cy - 8, 6, 17);
                g.fillRect(cx + 5, cy - 3, 6, 12);
                break;
            default: // gear
                g.drawOval(cx - 5, cy - 5, 10, 10);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    g.drawLine((int) (cx + Math.cos(a) * 7), (int) (cy + Math.sin(a) * 7),
                            (int) (cx + Math.cos(a) * 10), (int) (cy + Math.sin(a) * 10));
                }
                break;
        }
        g.setStroke(new BasicStroke(1f));
    }
}
