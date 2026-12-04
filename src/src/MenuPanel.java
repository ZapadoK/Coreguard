import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Title screen: enter a name, then play, view the leaderboard or read the instructions. */
public class MenuPanel extends JPanel {
    private final JTextField nameField = new JTextField("Player", 14);

    public MenuPanel(MainFrame frame) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(960, 700));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("COREGUARD", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.ACCENT);
        c.insets = new Insets(0, 0, 4, 0);
        add(title, c);

        JLabel sub = new JLabel("Hold the core. Shatter the swarm.", SwingConstants.CENTER);
        sub.setFont(Theme.BODY);
        sub.setForeground(Theme.TEXT);
        c.insets = new Insets(0, 0, 28, 0);
        add(sub, c);

        JLabel nameLabel = new JLabel("Your name:", SwingConstants.CENTER);
        nameLabel.setForeground(Theme.TEXT);
        nameLabel.setFont(Theme.BOLD);
        c.insets = new Insets(4, 0, 2, 0);
        add(nameLabel, c);

        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameField.setFont(Theme.BOLD);
        c.insets = new Insets(2, 0, 14, 0);
        add(nameField, c);

        c.insets = new Insets(6, 0, 6, 0);
        JButton play = new JButton("PLAY");
        JButton board = new JButton("LEADERBOARD");
        JButton help = new JButton("HOW TO PLAY");
        JButton exit = new JButton("EXIT");
        for (JButton b : new JButton[]{play, board, help, exit}) {
            Theme.styleButton(b);
            b.setPreferredSize(new Dimension(220, 40));
            add(b, c);
        }

        play.addActionListener(e -> {
            String error = validateName(nameField.getText());
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Invalid name", JOptionPane.WARNING_MESSAGE);
                return;
            }
            frame.startGame(nameField.getText().trim());
        });
        board.addActionListener(e -> frame.showLeaderboard());
        help.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "The core sits in the middle and automatically shoots anything inside its range circle.\n"
                        + "Enemies arrive from every direction. Don't let them touch the core!\n\n"
                        + "Kill enemies to earn gold, then buy upgrades in the side panel (or press 1-6).\n"
                        + "Click an enemy to focus fire on it.\n"
                        + "SPACE fires the Shatter Pulse: a ring that damages everything it crosses.\n"
                        + "P pauses. N skips the break between waves.\n"
                        + "Every 5th wave brings a Boss.",
                "How to Play", JOptionPane.INFORMATION_MESSAGE));
        exit.addActionListener(e -> System.exit(0));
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
        g.setStroke(new BasicStroke(1.5f));
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        for (int r = 120; r <= 520; r += 100) {
            g.setColor(new Color(110, 215, 255, 35));
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
        }
        g.dispose();
    }
}
