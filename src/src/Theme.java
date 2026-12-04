import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Shared colors, fonts and button styling so every screen looks the same. */
public final class Theme {
    public static final Color BG = new Color(10, 14, 28);
    public static final Color PANEL = new Color(18, 24, 44);
    public static final Color ACCENT = new Color(110, 215, 255);
    public static final Color TEXT = new Color(225, 235, 250);
    public static final Color GOLD = new Color(255, 215, 90);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 46);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);

    private Theme() { }

    public static void styleButton(JButton b) {
        b.setFont(BOLD);
        b.setBackground(new Color(32, 46, 84));
        b.setForeground(TEXT);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 110, 170)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }
}
