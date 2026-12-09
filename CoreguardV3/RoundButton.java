import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** A flat rounded button with an optional small second line, in the game's style. */
public class RoundButton extends JButton {
    private Color base;
    private String subText = "";

    public RoundButton(String text, Color base) {
        super(text);
        this.base = base;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setForeground(Theme.TEXT);
        setFont(Theme.BOLD);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setBase(Color c) {
        if (!c.equals(base)) {
            base = c;
            repaint();
        }
    }

    public void setSubText(String s) {
        String v = s == null ? "" : s;
        if (!v.equals(subText)) {
            subText = v;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int w = getWidth();
        int h = getHeight();

        Color c;
        if (!isEnabled()) c = Theme.SURFACE2;
        else if (getModel().isPressed()) c = base.darker();
        else if (getModel().isRollover()) c = Theme.lerp(base, Color.WHITE, 0.12);
        else c = base;

        g.setPaint(new GradientPaint(0, 0, Theme.lerp(c, Color.WHITE, 0.10), 0, h, c.darker()));
        g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g.setColor(Theme.alpha(Color.WHITE, isEnabled() ? 34 : 14));
        g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(isEnabled() ? getForeground() : Theme.MUTED);
        String text = getText();
        int tw = fm.stringWidth(text);
        if (subText.isEmpty()) {
            g.drawString(text, (w - tw) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        } else {
            g.drawString(text, (w - tw) / 2, h / 2 - 2);
            g.setFont(Theme.SMALL);
            FontMetrics sf = g.getFontMetrics();
            g.setColor(isEnabled() ? Theme.alpha(getForeground(), 190) : Theme.MUTED);
            g.drawString(subText, (w - sf.stringWidth(subText)) / 2, h / 2 + sf.getAscent() + 1);
        }
        g.dispose();
    }
}
