import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

/** CODEX tab: every enemy and ability. Enemies unlock when you reach the wave they first appear. */
public class CodexPanel extends JPanel {
    private final Navigator nav;
    private final List<Card> cards = new ArrayList<>();

    public CodexPanel(Navigator nav) {
        this.nav = nav;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(480, 612));

        JLabel title = new JLabel("CODEX", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));
        add(title, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.BG);
        list.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));

        list.add(header("ENEMIES"));
        // Polymorphism: every sample is an Enemy; draw() and getTypeName() differ per subclass.
        add(list, new Grunt(0, 0, 100, 0, 1), 1, "Basic walker. Heads straight for the core.");
        add(list, new Runner(0, 0, 100, 0, 1), 3, "Fast and fragile. Sprints in bursts.");
        add(list, new Splitter(0, 0, 100, 0, 1), 5, "Bursts into two Minis when destroyed.");
        add(list, new Mini(0, 0, 100, 0, 1), 5, "Tiny and quick. Released by Splitters.");
        add(list, new Tank(0, 0, 100, 0, 1), 7, "Slow and armored. Takes 25% less damage.");
        add(list, new Boss(0, 0, 100, 0, 1), 10, "Arrives every 10th wave. Enrages below half health.");

        list.add(header("ABILITIES"));
        Ability[] abilities = {new PulseAbility(), new FreezeAbility(), new OverchargeAbility()};
        for (Ability a : abilities) {
            Card c = new Card(null, a, 0, a.getDescription());
            cards.add(c);
            list.add(c);
            list.add(Box.createVerticalStrut(6));
        }

        JScrollPane scroll = new JScrollPane(list, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        Theme.styleScroll(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    private JLabel header(String text) {
        JLabel h = new JLabel("  " + text);
        h.setFont(Theme.MONO);
        h.setForeground(Theme.MUTED);
        h.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
        h.setAlignmentX(LEFT_ALIGNMENT);
        return h;
    }

    private void add(JPanel list, Enemy sample, int unlockWave, String desc) {
        Card c = new Card(sample, null, unlockWave, desc);
        cards.add(c);
        list.add(c);
        list.add(Box.createVerticalStrut(6));
    }

    public void refresh() {
        int best = nav.getProfile().getBestWave();
        for (Card c : cards) c.setBestWave(best);
    }

    private static class Card extends JComponent {
        private final Enemy enemy;
        private final Ability ability;
        private final int unlockWave;
        private final String desc;
        private int bestWave;

        Card(Enemy enemy, Ability ability, int unlockWave, String desc) {
            this.enemy = enemy;
            this.ability = ability;
            this.unlockWave = unlockWave;
            this.desc = desc;
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(448, 74));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        }

        void setBestWave(int w) {
            bestWave = w;
            repaint();
        }

        private boolean unlocked() { return ability != null || bestWave >= unlockWave; }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            // preview tile
            int tx = 10;
            int ty = 9;
            int ts = 56;
            g.setColor(new Color(13, 13, 18));
            g.fillRoundRect(tx, ty, ts, ts, 12, 12);
            Object oldClip = g.getClip();
            g.clipRect(tx, ty, ts, ts);
            if (!unlocked()) {
                g.setFont(Theme.BIG);
                g.setColor(Theme.MUTED);
                g.drawString("?", tx + ts / 2 - 6, ty + ts / 2 + 8);
            } else if (enemy != null) {
                enemy.setPosition(tx + ts / 2.0, ty + ts / 2.0);
                enemy.draw(g);
            } else {
                Color c = ability.getColor();
                g.setColor(Theme.alpha(c, 60));
                g.fillOval(tx + 8, ty + 8, ts - 16, ts - 16);
                g.setColor(c);
                g.setStroke(new java.awt.BasicStroke(3f));
                g.drawOval(tx + 8, ty + 8, ts - 16, ts - 16);
                g.setStroke(new java.awt.BasicStroke(1f));
                g.setFont(Theme.MONO);
                String k = ability.getKeyLabel();
                g.drawString(k, tx + ts / 2 - g.getFontMetrics().stringWidth(k) / 2, ty + ts / 2 + 4);
            }
            g.setClip((java.awt.Shape) oldClip);

            int x = tx + ts + 14;
            if (!unlocked()) {
                g.setFont(Theme.BOLD);
                g.setColor(Theme.MUTED);
                g.drawString("Locked", x, 30);
                g.setFont(Theme.SMALL);
                g.drawString("Reach wave " + unlockWave + " to discover this enemy.", x, 48);
            } else {
                String name = enemy != null ? enemy.getTypeName() : ability.getName();
                g.setFont(Theme.BOLD);
                g.setColor(Theme.TEXT);
                g.drawString(name, x, 24);
                g.setFont(Theme.SMALL);
                g.setColor(Theme.MUTED);
                g.drawString(desc, x, 41);
                g.setFont(Theme.MONO);
                g.setColor(Theme.AMBER);
                String stats = enemy != null
                        ? String.format("HP %.0f  SPEED %.0f  SCRAP %d  TOUCH %d", enemy.getMaxHp(), enemy.getBaseSpeed(),
                                enemy.getReward(), enemy.getContactDamage())
                        : "COOLDOWN " + (int) ability.getCooldown() + "s   KEY " + ability.getKeyLabel();
                g.drawString(stats, x, 59);
            }
            g.dispose();
        }
    }
}
