import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Shared colors, fonts and small helpers so every screen has the same dark / amber look. */
public final class Theme {
    public static final Color BG = new Color(9, 9, 12);
    public static final Color SURFACE = new Color(21, 21, 27);
    public static final Color SURFACE2 = new Color(31, 31, 39);
    public static final Color BORDER = new Color(52, 52, 62);
    public static final Color TEXT = new Color(234, 234, 240);
    public static final Color MUTED = new Color(138, 138, 152);
    public static final Color ACCENT = new Color(255, 104, 84);
    public static final Color AMBER = new Color(255, 184, 90);
    public static final Color ICE = new Color(140, 200, 255);
    public static final Color GOOD = new Color(110, 220, 150);
    public static final Color DANGER = new Color(255, 80, 80);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font H2 = new Font("SansSerif", Font.BOLD, 17);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 11);
    public static final Font MONO = new Font("Monospaced", Font.BOLD, 11);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 22);

    private Theme() { }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color lerp(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Thin dark scrollbar that matches the theme. */
    public static void styleScroll(JScrollPane sp) {
        JScrollBar bar = sp.getVerticalScrollBar();
        bar.setPreferredSize(new Dimension(8, 0));
        bar.setBackground(BG);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = BORDER;
                trackColor = BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) { return empty(); }

            @Override
            protected JButton createIncreaseButton(int orientation) { return empty(); }

            private JButton empty() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    public static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** 1234 -> "1,234"; 59800 -> "59.8K"; 2500000 -> "2.5M". */
    public static String fmt(long n) {
        if (n < 10_000) return String.format("%,d", n);
        if (n < 1_000_000) return trim(n / 1000.0) + "K";
        return trim(n / 1_000_000.0) + "M";
    }

    private static String trim(double v) {
        String s = String.format("%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    /** 5000 -> "1h 23m", 310 -> "5m 10s", 42 -> "42s". */
    public static String duration(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long sec = seconds % 60;
        if (h > 0) return h + "h " + m + "m";
        if (m > 0) return m + "m " + sec + "s";
        return sec + "s";
    }

    public static String time(long seconds) {
        return (seconds / 60) + ":" + String.format("%02d", seconds % 60);
    }
}
