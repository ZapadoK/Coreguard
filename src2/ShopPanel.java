import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Side panel: stats, upgrade buttons, abilities and game controls. */
public class ShopPanel extends JPanel {
    private GameEngine engine;
    private final JLabel goldLabel = makeLabel("", Theme.GOLD);
    private final JLabel scoreLabel = makeLabel("", Theme.TEXT);
    private final JLabel statsLabel = makeSmallLabel(new Color(170, 190, 220));
    private final JLabel messageLabel = makeLabel(" ", new Color(255, 150, 120));
    private final List<JButton> upgradeButtons = new ArrayList<>();
    private final List<JButton> abilityButtons = new ArrayList<>();
    private final JPanel upgradeHolder = fixedHeightGrid();
    private final JPanel abilityHolder = fixedHeightGrid();

    public ShopPanel(Runnable onNextWave, Runnable onPause, Runnable onQuit) {
        setPreferredSize(new Dimension(280, GameEngine.WORLD_SIZE));
        setBackground(Theme.PANEL);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(makeLabel("UPGRADES", Theme.ACCENT));
        add(goldLabel);
        add(scoreLabel);
        add(statsLabel);
        add(Box.createVerticalStrut(6));
        add(upgradeHolder);
        add(Box.createVerticalStrut(4));
        add(messageLabel);
        add(Box.createVerticalStrut(4));
        add(makeLabel("ABILITIES", Theme.ACCENT));
        add(abilityHolder);
        add(Box.createVerticalStrut(8));

        JPanel controls = fixedHeightGrid();
        controls.add(button("Next Wave  [N]", onNextWave));
        controls.add(button("Pause  [P]", onPause));
        controls.add(button("Quit to Menu", onQuit));
        add(controls);
        add(Box.createVerticalGlue());
    }

    private static JPanel fixedHeightGrid() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        Theme.styleCompact(b);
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

    private static JLabel makeSmallLabel(Color color) {
        JLabel l = makeLabel("", color);
        l.setFont(Theme.SMALL_BOLD);
        return l;
    }

    /** Connect to a fresh game and rebuild one button per upgrade and ability. */
    public void bind(GameEngine engine) {
        this.engine = engine;
        upgradeButtons.clear();
        upgradeHolder.removeAll();
        for (int i = 0; i < engine.getUpgrades().size(); i++) {
            final int index = i;
            JButton b = new JButton();
            Theme.styleCompact(b);
            b.addActionListener(e -> setMessage(this.engine.buyUpgrade(index)));
            upgradeButtons.add(b);
            upgradeHolder.add(b);
        }
        abilityButtons.clear();
        abilityHolder.removeAll();
        for (int i = 0; i < engine.getAbilities().size(); i++) {
            final int index = i;
            JButton b = new JButton();
            Theme.styleCompact(b);
            b.addActionListener(e -> {
                Ability a = this.engine.getAbilities().get(index);
                setMessage(this.engine.useAbility(index) ? a.getName() + " activated!" : a.getName() + " is recharging.");
            });
            abilityButtons.add(b);
            abilityHolder.add(b);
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
        setText(scoreLabel, "Score: " + engine.getScore() + "    Kills: " + engine.getKills());
        setText(statsLabel, String.format("<html>Dmg %.0f   Range %.0f   Rate %.1f/s<br>Targets %d   Crit %d%%   Drones %d</html>",
                core.getDamage(), core.getRange(), core.getFireRate(), core.getTargets(),
                (int) Math.round(core.getCritChance() * 100), core.getDrones()));

        List<Upgrade> upgrades = engine.getUpgrades();
        for (int i = 0; i < upgradeButtons.size(); i++) {
            Upgrade u = upgrades.get(i);
            JButton b = upgradeButtons.get(i);
            String text = u.isMaxed()
                    ? "[" + (i + 1) + "] " + u.getName() + "   MAX"
                    : "[" + (i + 1) + "] " + u.getName() + "   Lv" + u.getLevel() + "  -  " + u.getCost() + "g";
            if (!text.equals(b.getText())) b.setText(text);
            b.setToolTipText(u.getDescription());
            boolean enabled = !u.isMaxed() && engine.getGold() >= u.getCost();
            if (b.isEnabled() != enabled) b.setEnabled(enabled);
        }

        List<Ability> abilities = engine.getAbilities();
        for (int i = 0; i < abilityButtons.size(); i++) {
            Ability a = abilities.get(i);
            JButton b = abilityButtons.get(i);
            String text = "[" + a.getKeyLabel() + "] " + a.getName() + (a.isReady() ? "   READY" : "   " + a.getSecondsLeft() + "s");
            if (!text.equals(b.getText())) b.setText(text);
            b.setToolTipText(a.getDescription());
        }
    }

    private void setText(JLabel label, String text) {
        if (!text.equals(label.getText())) label.setText(text);
    }
}
