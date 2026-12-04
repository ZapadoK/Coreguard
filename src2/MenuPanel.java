import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** Title screen: enter a name, pick a difficulty, then play, view the leaderboard or read the instructions. */
public class MenuPanel extends JPanel {
    private static final int DOTS = 16;
    private final JTextField nameField = new JTextField("Player", 14);
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    private double time = 0;

    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(980, 700));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("COREGUARD", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT);
        c.insets = new Insets(0, 0, 2, 0);
        add(title, c);

        JLabel sub = new JLabel("Hold the core. Shatter the swarm.", SwingConstants.CENTER);
        sub.setFont(Theme.BODY);
        sub.setForeground(Theme.TEXT);
        c.insets = new Insets(0, 0, 26, 0);
        add(sub, c);

        add(label("Your name:"), c1(c, 2, 0));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameField.setFont(Theme.BOLD);
        add(nameField, c1(c, 2, 10));

        add(label("Difficulty:"), c1(c, 2, 0));
        difficultyBox.setSelectedItem(Difficulty.NORMAL);
        difficultyBox.setFont(Theme.BOLD);
        difficultyBox.setFocusable(false);
        add(difficultyBox, c1(c, 2, 16));

        JButton play = new JButton("PLAY");
        JButton board = new JButton("LEADERBOARD");
        JButton help = new JButton("HOW TO PLAY");
        JButton exit = new JButton("EXIT");
        for (JButton b : new JButton[]{play, board, help, exit}) {
            Theme.styleButton(b);
            b.setPreferredSize(new Dimension(230, 40));
            add(b, c1(c, 6, 6));
        }

        play.addActionListener(e -> {
            String error = validateName(nameField.getText());
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Invalid name", JOptionPane.WARNING_MESSAGE);
                return;
            }
            frame.startGame(nameField.getText().trim(), (Difficulty) difficultyBox.getSelectedItem());
        });
        board.addActionListener(e -> frame.showLeaderboard());
        help.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "The core sits in the middle and automatically shoots anything inside its range circle.\n"
                        + "Enemies arrive from every direction. Don't let them touch the core!\n\n"
                        + "Kill enemies to earn gold, then buy upgrades in the side panel (or press 1-8).\n"
                        + "Click an enemy to focus fire on it.\n\n"
                        + "ABILITIES\n"
                        + "SPACE  Shatter Pulse: a ring that damages everything it crosses\n"
                        + "Q  Freeze: enemies crawl for 4 seconds\n"
                        + "E  Overcharge: double damage for 6 seconds\n\n"
                        + "P pauses. N skips the break between waves.\n"
                        + "Watch out: Splitters burst into Minis, and every 5th wave brings a Boss.",
                "How to Play", JOptionPane.INFORMATION_MESSAGE));
        exit.addActionListener(e -> System.exit(0));

        // Animation loop for the background.
        new Timer(33, e -> {
            time += 0.033;
            if (isShowing()) repaint();
        }).start();
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(Theme.TEXT);
        l.setFont(Theme.BOLD);
        return l;
    }

    private GridBagConstraints c1(GridBagConstraints base, int top, int bottom) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.insets = new Insets(top, 0, bottom, 0);
        return c;
    }

    /** Returns an error message, or null if the name is fine. */
    static String validateName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Please enter a name.";
        String name = raw.trim();
        if (name.length() > 12) return "Name must be 12 characters or fewer.";
        if (!name.matches("[A-Za-z0-9 ]+")) return "Use only letters, numbers and spaces.";
        return null;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        g.setPaint(new RadialGradientPaint(cx, cy, 560, new float[]{0f, 1f},
                new Color[]{new Color(22, 36, 70), new Color(5, 7, 16)}));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setStroke(new BasicStroke(1.5f));
        for (int r = 120; r <= 560; r += 110) {
            g.setColor(new Color(110, 215, 255, 32));
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
        }
        // the core's range ring, slowly rotating dashes
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{16f, 10f}, (float) ((time * 20) % 26)));
        g.setColor(new Color(110, 215, 255, 90));
        g.drawOval(cx - 200, cy - 200, 400, 400);

        // enemies drifting toward the core and getting shot at the ring
        for (int i = 0; i < DOTS; i++) {
            double progress = (time * 0.12 + i / (double) DOTS) % 1.0;
            double angle = i * 2.399963;            // golden angle spreads them evenly
            double radius = 560 * (1 - progress);
            if (radius < 200) continue;              // "destroyed" at the range ring
            int x = (int) (cx + Math.cos(angle) * radius);
            int y = (int) (cy + Math.sin(angle) * radius);
            g.setColor(new Color(255, 90, 100, 45));
            g.fillOval(x - 14, y - 14, 28, 28);
            g.setColor(new Color(240, 80, 90, 190));
            g.fillOval(x - 7, y - 7, 14, 14);
            if (radius < 260) {
                g.setColor(new Color(255, 245, 150, 150));
                g.drawLine(cx, cy, x, y);
            }
        }
        g.dispose();
    }
}
