import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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

/** BUILD tab: spend banked scrap on permanent upgrades. */
public class FoundryPanel extends JPanel {
    private final Navigator nav;
    private BuyMode mode = BuyMode.X1;
    private final RoundButton[] modeButtons = new RoundButton[BuyMode.values().length];
    private final ScrapChip chip = new ScrapChip();
    private final JLabel statsLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final Footer footer = new Footer();
    private final List<UpgradeRow> rows = new ArrayList<>();

    public FoundryPanel(Navigator nav) {
        this.nav = nav;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(480, 612));

        // ----- header -----
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 6, 16));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = new JLabel("FOUNDRY", SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        titleRow.add(title, BorderLayout.CENTER);
        chip.setPreferredSize(new Dimension(118, 30));
        titleRow.add(chip, BorderLayout.EAST);
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        spacer.setPreferredSize(new Dimension(118, 30));
        titleRow.add(spacer, BorderLayout.WEST);
        header.add(titleRow);

        JLabel sub = new JLabel("Permanent upgrades. Kept forever, even after a run ends.", SwingConstants.CENTER);
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        header.add(wrap(sub));

        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        modeRow.setOpaque(false);
        JLabel buy = new JLabel("BUY");
        buy.setFont(Theme.MONO);
        buy.setForeground(Theme.MUTED);
        modeRow.add(buy);
        BuyMode[] modes = BuyMode.values();
        for (int i = 0; i < modes.length; i++) {
            final BuyMode m = modes[i];
            RoundButton b = new RoundButton(m.toString(), Theme.SURFACE2);
            b.setPreferredSize(new Dimension(74, 28));
            b.addActionListener(e -> {
                mode = m;
                refresh();
            });
            modeButtons[i] = b;
            modeRow.add(b);
        }
        header.add(modeRow);

        statsLabel.setFont(Theme.SMALL_BOLD);
        statsLabel.setForeground(Theme.AMBER);
        header.add(wrap(statsLabel));
        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.GOOD);
        header.add(wrap(statusLabel));
        add(header, BorderLayout.NORTH);

        // ----- upgrade list -----
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.BG);
        list.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 14));
        UpgradeCategory current = null;
        List<Upgrade> upgrades = nav.getProfile().getFoundry().getUpgrades();
        for (int i = 0; i < upgrades.size(); i++) {
            Upgrade u = upgrades.get(i);
            if (u.getCategory() != current) {
                current = u.getCategory();
                JLabel h = new JLabel("  " + current);
                h.setFont(Theme.MONO);
                h.setForeground(Theme.MUTED);
                h.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
                h.setAlignmentX(LEFT_ALIGNMENT);
                list.add(h);
            }
            UpgradeRow row = new UpgradeRow(i, u);
            rows.add(row);
            list.add(row);
            list.add(Box.createVerticalStrut(6));
        }
        JScrollPane scroll = new JScrollPane(list, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        Theme.styleScroll(scroll);
        add(scroll, BorderLayout.CENTER);

        // ----- footer -----
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(4, 16, 8, 16));
        footer.setPreferredSize(new Dimension(448, 52));
        south.add(footer, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private static JComponent wrap(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    public void refresh() {
        PlayerProfile p = nav.getProfile();
        Foundry f = p.getFoundry();
        chip.setValue(Theme.fmt(p.getScrap()));

        BuyMode[] modes = BuyMode.values();
        for (int i = 0; i < modes.length; i++) {
            modeButtons[i].setBase(modes[i] == mode ? Theme.ACCENT : Theme.SURFACE2);
        }
        Core c = f.buildPreviewCore();
        statsLabel.setText(String.format("DMG %.0f   RNG %.0f   RATE %.1f/s   HP %d   CRIT %d%%   DRONES %d",
                c.getDamage(), c.getRange(), c.getFireRate(), c.getMaxHp(),
                (int) Math.round(c.getCritChance() * 100), c.getDrones()));
        for (UpgradeRow r : rows) r.update(f, mode, p.getScrap());
        footer.setValues(f.getYieldMultiplier(), p.getOfflineRate(), f.getVaultHours());
    }

    private void buy(int index) {
        PlayerProfile p = nav.getProfile();
        Upgrade u = p.getFoundry().getUpgrades().get(index);
        int bought = p.getFoundry().buy(index, mode, p);
        if (bought > 0) {
            nav.save();
            statusLabel.setText(u.getName() + " +" + bought + " (now Lv " + u.getLevel() + ")");
        } else {
            statusLabel.setText("Not enough scrap.");
        }
        refresh();
    }

    // ---------- inner components ----------

    private class UpgradeRow extends JPanel {
        private final int index;
        private final Upgrade upgrade;
        private final RoundButton button = new RoundButton("", new Color(200, 130, 50));
        private final Info info = new Info();

        UpgradeRow(int index, Upgrade upgrade) {
            super(new BorderLayout(8, 0));
            this.index = index;
            this.upgrade = upgrade;
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            Dimension d = new Dimension(448, 62);
            setPreferredSize(d);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            add(info, BorderLayout.CENTER);
            button.setPreferredSize(new Dimension(104, 62));
            button.addActionListener(e -> buy(UpgradeRow.this.index));
            add(button, BorderLayout.EAST);
        }

        void update(Foundry f, BuyMode m, long scrap) {
            info.set(upgrade);
            if (upgrade.isMaxed()) {
                button.setText("MAX");
                button.setSubText("");
                button.setEnabled(false);
                return;
            }
            PurchaseQuote q = f.quote(index, m, scrap);
            button.setText(Theme.fmt(q.getCost()));
            button.setSubText(q.getLevels() > 1 ? "+" + q.getLevels() + " levels" : "scrap");
            button.setEnabled(q.isAffordable());
        }
    }

    private static class Info extends JComponent {
        private String name = "";
        private String desc = "";
        private int level;
        private int max = 1;
        private Color color = Theme.AMBER;

        void set(Upgrade u) {
            name = u.getName();
            desc = u.getDescription();
            level = u.getLevel();
            max = u.getMaxLevel();
            switch (u.getCategory()) {
                case COMBAT: color = Theme.ACCENT; break;
                case DEFENSE: color = Theme.ICE; break;
                default: color = Theme.AMBER; break;
            }
            repaint();
        }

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

            g.setColor(Theme.alpha(color, 50));
            g.fillOval(10, 14, 34, 34);
            g.setColor(color);
            g.setFont(Theme.H2);
            String letter = name.isEmpty() ? "?" : name.substring(0, 1);
            g.drawString(letter, 27 - g.getFontMetrics().stringWidth(letter) / 2, 37);

            g.setFont(Theme.BOLD);
            g.setColor(Theme.TEXT);
            g.drawString(name, 54, 22);
            g.setFont(Theme.MONO);
            g.setColor(Theme.MUTED);
            String lv = "LV " + level + (max < 1000 ? " / " + max : "");
            g.drawString(lv, w - 10 - g.getFontMetrics().stringWidth(lv), 22);
            g.setFont(Theme.SMALL);
            g.drawString(desc, 54, 39);

            int bx = 54;
            int bw = w - 54 - 10;
            g.setColor(Theme.SURFACE2);
            g.fillRoundRect(bx, 48, bw, 5, 5, 5);
            if (level > 0) {
                g.setColor(color);
                g.fillRoundRect(bx, 48, Math.max(5, (int) (bw * level / (double) max)), 5, 5, 5);
            }
            g.dispose();
        }
    }

    private static class ScrapChip extends JComponent {
        private String value = "0";

        void setValue(String v) {
            if (!v.equals(value)) {
                value = v;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.setColor(Theme.AMBER);
            g.fillOval(10, 10, 10, 10);
            g.setFont(Theme.BOLD);
            g.setColor(Theme.TEXT);
            g.drawString(value, 26, 20);
            g.dispose();
        }
    }

    private static class Footer extends JComponent {
        private double yield = 1;
        private double rate;
        private double hours;

        void setValues(double yield, double rate, double hours) {
            this.yield = yield;
            this.rate = rate;
            this.hours = hours;
            repaint();
        }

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
            String[] big = {"x" + String.format("%.2f", yield), "~" + String.format("%.2f", rate), String.format("%.0fh", hours)};
            String[] small = {"SCRAP YIELD", "SCRAP/SEC AWAY", "VAULT SIZE"};
            for (int i = 0; i < 3; i++) {
                int cx = w / 6 + i * w / 3;
                g.setFont(Theme.H2);
                g.setColor(Theme.AMBER);
                g.drawString(big[i], cx - g.getFontMetrics().stringWidth(big[i]) / 2, 24);
                g.setFont(Theme.MONO);
                g.setColor(Theme.MUTED);
                g.drawString(small[i], cx - g.getFontMetrics().stringWidth(small[i]) / 2, 41);
            }
            g.dispose();
        }
    }
}
