import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Home screen: stats, the core, the offline vault, difficulty and the big START RUN button. */
public class HomePanel extends JPanel {
    private static final int[] MILESTONES = {5, 10, 15, 20, 30, 40, 50, 75, 100};

    private final Navigator nav;
    private final StatCell scrapCell = new StatCell("SCRAP", Theme.AMBER);
    private final StatCell waveCell = new StatCell("BEST WAVE", Theme.ACCENT);
    private final StatCell runsCell = new StatCell("RUNS", Theme.ICE);
    private final CommanderLine commanderLine = new CommanderLine();
    private final CorePreview preview = new CorePreview();
    private final MeterBar milestoneBar = new MeterBar();
    private final VaultCard vaultCard;
    private final RoundButton[] diffButtons;
    private final RoundButton startButton = new RoundButton("START RUN", Theme.ACCENT);

    public HomePanel(Navigator nav) {
        this.nav = nav;
        setBackground(Theme.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 8, 16));
        setPreferredSize(new Dimension(480, 612));

        JPanel stats = new JPanel(new GridLayout(1, 3, 8, 0));
        stats.setOpaque(false);
        stats.add(scrapCell);
        stats.add(waveCell);
        stats.add(runsCell);
        add(fixed(stats, 62));
        add(Box.createVerticalStrut(10));

        add(fixed(commanderLine, 20));
        add(fixed(preview, 206));
        add(Box.createVerticalStrut(6));
        add(fixed(milestoneBar, 34));
        add(Box.createVerticalStrut(8));

        vaultCard = new VaultCard();
        add(fixed(vaultCard, 78));
        add(Box.createVerticalStrut(10));

        Difficulty[] levels = Difficulty.values();
        diffButtons = new RoundButton[levels.length];
        JPanel diffRow = new JPanel(new GridLayout(1, levels.length, 6, 0));
        diffRow.setOpaque(false);
        for (int i = 0; i < levels.length; i++) {
            final Difficulty d = levels[i];
            RoundButton b = new RoundButton(d.toString().toUpperCase(), Theme.SURFACE2);
            b.addActionListener(e -> {
                nav.getProfile().setDifficulty(d);
                nav.save();
                refresh();
            });
            diffButtons[i] = b;
            diffRow.add(b);
        }
        add(fixed(diffRow, 36));
        add(Box.createVerticalStrut(8));

        startButton.setFont(Theme.H2);
        startButton.addActionListener(e -> nav.startRun());
        add(fixed(startButton, 54));
        add(Box.createVerticalGlue());

        new Timer(40, e -> {
            if (isShowing()) {
                preview.tick(0.04);
                vaultCard.repaint();
            }
        }).start();
    }

    private static JComponent fixed(JComponent c, int height) {
        c.setPreferredSize(new Dimension(448, height));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        c.setMinimumSize(new Dimension(100, height));
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    /** Re-reads the profile and updates every label. */
    public void refresh() {
        PlayerProfile p = nav.getProfile();
        long now = System.currentTimeMillis();
        scrapCell.setValue(Theme.fmt(p.getScrap()));
        waveCell.setValue(String.valueOf(p.getBestWave()));
        runsCell.setValue(String.valueOf(p.getRuns()));
        commanderLine.setText(p.getPlayerName());

        Core c = p.getFoundry().buildPreviewCore();
        preview.setStats(String.format("DMG %.0f   RNG %.0f   RATE %.1f/s   HP %d", c.getDamage(), c.getRange(), c.getFireRate(), c.getMaxHp()));

        int next = MILESTONES[MILESTONES.length - 1];
        for (int m : MILESTONES) {
            if (m > p.getBestWave()) { next = m; break; }
        }
        milestoneBar.setState(p.getBestWave() / (double) next, Theme.ACCENT,
                "NEXT MILESTONE", "reach wave " + next + "   (best " + p.getBestWave() + ")");

        Difficulty[] levels = Difficulty.values();
        for (int i = 0; i < levels.length; i++) {
            diffButtons[i].setBase(levels[i] == p.getDifficulty() ? Theme.ACCENT : Theme.SURFACE2);
        }
        startButton.setSubText(p.getDifficulty() + " difficulty");
        vaultCard.refresh(now);
    }

    // ---------- small inner components ----------

    /** One of the three number tiles at the top. */
    private static class StatCell extends JComponent {
        private final String label;
        private final Color color;
        private String value = "0";

        StatCell(String label, Color color) {
            this.label = label;
            this.color = color;
        }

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
            int w = getWidth();
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(0, 0, w - 1, getHeight() - 1, 14, 14);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(0, 0, w - 1, getHeight() - 1, 14, 14);
            g.setColor(Theme.alpha(color, 70));
            g.fillOval(w / 2 - 8, 8, 16, 16);
            g.setColor(color);
            g.fillOval(w / 2 - 4, 12, 8, 8);
            g.setFont(Theme.BIG);
            g.setColor(Theme.TEXT);
            g.drawString(value, (w - g.getFontMetrics().stringWidth(value)) / 2, 44);
            g.setFont(Theme.MONO);
            g.setColor(Theme.MUTED);
            g.drawString(label, (w - g.getFontMetrics().stringWidth(label)) / 2, 57);
            g.dispose();
        }
    }

    /** "AEGIS CORE" on the left, the commander's name on the right. */
    private static class CommanderLine extends JComponent {
        private String name = "";

        void setText(String n) {
            name = n;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            g.setFont(Theme.MONO);
            g.setColor(Theme.ACCENT);
            g.drawString("AEGIS CORE", 2, 14);
            g.setColor(Theme.MUTED);
            String r = "CMDR  " + name.toUpperCase();
            g.drawString(r, getWidth() - g.getFontMetrics().stringWidth(r) - 2, 14);
            g.dispose();
        }
    }

    /** The offline vault: shows what has piled up while you were away, with a CLAIM button. */
    private class VaultCard extends JPanel {
        private final RoundButton claim = new RoundButton("CLAIM", Theme.AMBER.darker());
        private long pending;
        private double fill;
        private String caption = "";

        VaultCard() {
            super(new BorderLayout());
            setOpaque(false);
            claim.setPreferredSize(new Dimension(96, 40));
            claim.addActionListener(e -> {
                long got = nav.getProfile().claimVault(System.currentTimeMillis());
                nav.save();
                HomePanel.this.refresh();
            });
            JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 19));
            east.setOpaque(false);
            east.add(claim);
            add(east, BorderLayout.EAST);
        }

        void refresh(long now) {
            PlayerProfile p = nav.getProfile();
            pending = p.getPendingVault(now);
            fill = p.getVaultFill(now);
            long left = p.getVaultCapSeconds() - p.getSecondsAway(now);
            caption = String.format("~%.2f scrap/sec   %s", p.getOfflineRate(),
                    left <= 0 ? "VAULT FULL" : "full in " + Theme.duration(left));
            claim.setEnabled(pending >= 1);
            if (pending >= 1) claim.setSubText("");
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

            g.setFont(Theme.MONO);
            g.setColor(Theme.MUTED);
            g.drawString("OFFLINE VAULT", 14, 20);
            g.setFont(Theme.BIG);
            g.setColor(pending > 0 ? Theme.AMBER : Theme.MUTED);
            g.drawString("+" + Theme.fmt(pending), 14, 44);
            g.setFont(Theme.SMALL);
            g.setColor(Theme.MUTED);
            g.drawString(caption, 14, 63);

            int bw = w - 14 - 122;
            g.setColor(Theme.SURFACE2);
            g.fillRoundRect(14, h - 11, bw, 5, 5, 5);
            g.setColor(Theme.AMBER);
            g.fillRoundRect(14, h - 11, Math.max(5, (int) (bw * fill)), 5, 5, 5);
            g.dispose();
        }
    }
}
