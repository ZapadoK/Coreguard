import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Side panel: stats, upgrade buttons and game controls. */
public class ShopPanel extends JPanel {
    private GameEngine engine;
    private final JLabel goldLabel = makeLabel("", Theme.GOLD);
    private final JLabel scoreLabel = makeLabel("", Theme.TEXT);
    private final JLabel statsLabel = makeLabel("", Theme.TEXT);
    private final JLabel messageLabel = makeLabel(" ", new Color(255, 150, 120));
    private final List<JButton> upgradeButtons = new ArrayList<>();
    private final JPanel upgradeHolder = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JButton pulseButton = new JButton();

    public ShopPanel(Runnable onNextWave, Runnable onPause, Runnable onQuit) {
        setPreferredSize(new Dimension(260, GameEngine.WORLD_SIZE));
        setBackground(Theme.PANEL);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(makeLabel("UPGRADES", Theme.ACCENT));
        add(goldLabel);
        add(scoreLabel);
        add(statsLabel);
        add(javax.swing.Box.createVerticalStrut(8));

        upgradeHolder.setOpaque(false);
        add(upgradeHolder);
        add(javax.swing.Box.createVerticalStrut(8));
        add(messageLabel);
        add(javax.swing.Box.createVerticalStrut(8));

        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 6));
        controls.setOpaque(false);

        Theme.styleButton(pulseButton);
        pulseButton.addActionListener(e -> {
            if (engine != null && !engine.triggerPulse()) {
                messageLabel.setText("Shatter Pulse is recharging.");
            }
        });
        controls.add(pulseButton);

        controls.add(button("Next Wave  [N]", onNextWave));
        controls.add(button("Pause  [P]", onPause));
        controls.add(button("Quit to Menu", onQuit));
        add(controls);
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        Theme.styleButton(b);
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JLabel makeLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(Theme.BOLD);
        l.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        return l;
    }

    /** Connect to a fresh game and rebuild one button per upgrade. */
    public void bind(GameEngine engine) {
        this.engine = engine;
        upgradeButtons.clear();
        upgradeHolder.removeAll();
        List<Upgrade> upgrades = engine.getUpgrades();
        for (int i = 0; i < upgrades.size(); i++) {
            final int index = i;
            JButton b = new JButton();
            Theme.styleButton(b);
            b.addActionListener(e -> setMessage(this.engine.buyUpgrade(index)));
            upgradeButtons.add(b);
            upgradeHolder.add(b);
        }
        messageLabel.setText(" ");
        revalidate();
        refresh();
    }

    public void setMessage(String text) {
        messageLabel.setText(text == null || text.isEmpty() ? " " : text);
    }

    /** Called every frame; only touches a component when its text really changed. */
    public void refresh() {
        if (engine == null) return;
        Core core = engine.getCore();
        setText(goldLabel, "Gold: " + engine.getGold());
        setText(scoreLabel, "Score: " + engine.getScore() + "   Kills: " + engine.getKills());
        setText(statsLabel, String.format("<html>Damage %.0f   Range %.0f<br>Rate %.1f/s   Targets %d</html>",
                core.getDamage(), core.getRange(), core.getFireRate(), core.getTargets()));

        List<Upgrade> upgrades = engine.getUpgrades();
        for (int i = 0; i < upgradeButtons.size(); i++) {
            Upgrade u = upgrades.get(i);
            JButton b = upgradeButtons.get(i);
            String text = u.isMaxed()
                    ? "[" + (i + 1) + "] " + u.getName() + "  MAX"
                    : "[" + (i + 1) + "] " + u.getName() + "  Lv" + u.getLevel() + "  -  " + u.getCost() + "g";
            if (!text.equals(b.getText())) b.setText(text);
            b.setToolTipText(u.getDescription());
            boolean enabled = !u.isMaxed() && engine.getGold() >= u.getCost();
            if (b.isEnabled() != enabled) b.setEnabled(enabled);
        }

        String pulse = core.canPulse() ? "Shatter Pulse  [SPACE]  READY"
                : "Shatter Pulse  " + (int) Math.ceil((1 - core.getPulseProgress()) * Core.PULSE_COOLDOWN) + "s";
        if (!pulse.equals(pulseButton.getText())) pulseButton.setText(pulse);
    }

    private void setText(JLabel label, String text) {
        if (!text.equals(label.getText())) label.setText(text);
    }
}
