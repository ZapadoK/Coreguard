import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Shared colors, fonts and button styling so every screen looks the same. */
public final class Theme {
    public static final Color BG = new Color(8, 11, 24);
    public static final Color PANEL = new Color(15, 21, 40);
    public static final Color ACCENT = new Color(110, 215, 255);
    public static final Color TEXT = new Color(225, 235, 250);
    public static final Color GOLD = new Color(255, 215, 90);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 52);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);

    private Theme() { }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static void styleButton(JButton b) {
        style(b, BOLD, 6, 10);
    }

    /** Smaller button used in the shop so everything fits. */
    public static void styleCompact(JButton b) {
        style(b, SMALL_BOLD, 4, 8);
    }

    private static void style(JButton b, Font font, int vPad, int hPad) {
        b.setFont(font);
        b.setBackground(new Color(28, 42, 78));
        b.setForeground(TEXT);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 110, 170)),
                BorderFactory.createEmptyBorder(vPad, hPad, vPad, hPad)));
    }
}
