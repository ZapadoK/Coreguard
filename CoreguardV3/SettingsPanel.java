import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** SETTINGS tab: commander name, effects, help and reset. */
public class SettingsPanel extends JPanel {
    private final Navigator nav;
    private final JTextField nameField = new JTextField(10);
    private final JLabel nameMessage = new JLabel(" ");
    private final RoundButton shakeButton = new RoundButton("ON", Theme.ACCENT);
    private final RoundButton particleButton = new RoundButton("ON", Theme.ACCENT);

    public SettingsPanel(Navigator nav) {
        this.nav = nav;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        setPreferredSize(new Dimension(480, 612));

        JLabel title = new JLabel("SETTINGS", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        stretch(title);
        add(title);
        add(Box.createVerticalStrut(14));

        // commander name
        nameField.setFont(Theme.BOLD);
        nameField.setBackground(Theme.SURFACE2);
        nameField.setForeground(Theme.TEXT);
        nameField.setCaretColor(Theme.TEXT);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        RoundButton save = new RoundButton("SAVE", Theme.ACCENT);
        save.addActionListener(e -> saveName());
        JPanel nameControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nameControls.setOpaque(false);
        nameControls.add(nameField);
        nameControls.add(save);
        add(row("Commander name", "Shown on the leaderboard", nameControls));
        nameMessage.setFont(Theme.SMALL);
        nameMessage.setForeground(Theme.DANGER);
        nameMessage.setAlignmentX(LEFT_ALIGNMENT);
        add(nameMessage);
        add(Box.createVerticalStrut(6));

        shakeButton.setPreferredSize(new Dimension(76, 34));
        shakeButton.addActionListener(e -> {
            PlayerProfile p = nav.getProfile();
            p.setShakeEnabled(!p.isShakeEnabled());
            nav.save();
            refresh();
        });
        add(row("Screen shake", "The camera shakes when the core is hit", shakeButton));
        add(Box.createVerticalStrut(8));

        particleButton.setPreferredSize(new Dimension(76, 34));
        particleButton.addActionListener(e -> {
            PlayerProfile p = nav.getProfile();
            p.setParticlesEnabled(!p.isParticlesEnabled());
            nav.save();
            refresh();
        });
        add(row("Explosion effects", "Turn off for better performance", particleButton));
        add(Box.createVerticalStrut(8));

        RoundButton help = new RoundButton("OPEN", Theme.SURFACE2);
        help.setPreferredSize(new Dimension(76, 34));
        help.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "The core sits in the middle and shoots anything inside its range ring.\n"
                        + "Enemies arrive from every direction. Don't let them touch the core!\n\n"
                        + "Runs earn SCRAP. Spend it in BUILD on permanent upgrades.\n"
                        + "Your vault also earns scrap while you are away. Claim it on HOME.\n\n"
                        + "In a run: click an enemy to focus fire.\n"
                        + "SPACE = Shatter Pulse   Q = Freeze   E = Overcharge\n"
                        + "P = pause   N = skip the break before the next wave",
                "How to Play", JOptionPane.INFORMATION_MESSAGE));
        add(row("How to play", "Controls and tips", help));
        add(Box.createVerticalStrut(8));

        RoundButton reset = new RoundButton("RESET", new java.awt.Color(150, 40, 40));
        reset.setPreferredSize(new Dimension(76, 34));
        reset.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "This erases your scrap, upgrades and records. It cannot be undone.\nReset everything?",
                    "Reset progress", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                nav.getProfile().resetProgress(System.currentTimeMillis());
                nav.save();
                nameMessage.setText("Progress reset.");
            }
        });
        add(row("Reset progress", "Danger zone: erases the whole save", reset));
        add(Box.createVerticalGlue());

        JLabel foot = new JLabel("Coreguard v3  -  saved in coreguard_save.properties", SwingConstants.CENTER);
        foot.setFont(Theme.SMALL);
        foot.setForeground(Theme.MUTED);
        stretch(foot);
        add(foot);
    }

    /** Lets a centered label use the full width so BoxLayout keeps everything aligned. */
    private static void stretch(JLabel l) {
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private JComponent row(String title, String desc, JComponent control) {
        JPanel r = new JPanel(new BorderLayout(8, 0));
        r.setBackground(Theme.SURFACE);
        r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 8)));
        JLabel l = new JLabel("<html><b>" + title + "</b><br><span style='font-size:9px'>" + desc + "</span></html>");
        l.setFont(Theme.BODY);
        l.setForeground(Theme.TEXT);
        r.add(l, BorderLayout.CENTER);
        r.add(control, BorderLayout.EAST);
        r.setAlignmentX(LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        r.setPreferredSize(new Dimension(448, 66));
        return r;
    }

    /** Returns an error message, or null if the name is fine. */
    static String validateName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Please enter a name.";
        String name = raw.trim();
        if (name.length() > 12) return "Name must be 12 characters or fewer.";
        if (!name.matches("[A-Za-z0-9 ]+")) return "Use only letters, numbers and spaces.";
        return null;
    }

    private void saveName() {
        String error = validateName(nameField.getText());
        if (error != null) {
            nameMessage.setForeground(Theme.DANGER);
            nameMessage.setText(error);
            return;
        }
        nav.getProfile().setPlayerName(nameField.getText());
        nav.save();
        nameMessage.setForeground(Theme.GOOD);
        nameMessage.setText("Saved.");
    }

    public void refresh() {
        PlayerProfile p = nav.getProfile();
        if (!nameField.hasFocus()) nameField.setText(p.getPlayerName());
        shakeButton.setText(p.isShakeEnabled() ? "ON" : "OFF");
        shakeButton.setBase(p.isShakeEnabled() ? Theme.ACCENT : Theme.SURFACE2);
        particleButton.setText(p.isParticlesEnabled() ? "ON" : "OFF");
        particleButton.setBase(p.isParticlesEnabled() ? Theme.ACCENT : Theme.SURFACE2);
    }
}
