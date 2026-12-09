import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Shown after a run: what you earned and where it went. */
public class ResultPanel extends JPanel {
    private final Report report = new Report();

    public ResultPanel(Navigator nav) {
        super(new BorderLayout());
        setBackground(Theme.BG);
        setPreferredSize(new Dimension(480, 676));
        add(report, BorderLayout.CENTER);

        RoundButton again = new RoundButton("RUN AGAIN", Theme.ACCENT);
        again.setFont(Theme.H2);
        again.setPreferredSize(new Dimension(300, 52));
        again.addActionListener(e -> nav.startRun());
        RoundButton home = new RoundButton("HOME", Theme.SURFACE2);
        home.setPreferredSize(new Dimension(300, 40));
        home.addActionListener(e -> nav.showScreen(Navigator.HOME));

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        south.setPreferredSize(new Dimension(480, 128));
        south.add(again);
        south.add(home);
        add(south, BorderLayout.SOUTH);
    }

    public void show(RunResult result, long bank) {
        report.set(result, bank);
    }

    private static class Report extends JComponent {
        private RunResult r;
        private long bank;

        void set(RunResult r, long bank) {
            this.r = r;
            this.bank = bank;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (r == null) return;
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            int w = getWidth();

            g.setFont(Theme.MONO);
            g.setColor(r.isDestroyed() ? Theme.DANGER : Theme.MUTED);
            center(g, r.isDestroyed() ? "CORE DESTROYED" : "RUN ENDED", w / 2, 70);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 64));
            g.setColor(Theme.TEXT);
            center(g, String.valueOf(r.getWave()), w / 2, 140);
            g.setFont(Theme.MONO);
            g.setColor(Theme.MUTED);
            center(g, "WAVE REACHED", w / 2, 160);
            if (r.isNewBest()) {
                g.setColor(Theme.ACCENT);
                g.fillRoundRect(w / 2 - 54, 172, 108, 22, 11, 11);
                g.setColor(Theme.TEXT);
                center(g, "NEW BEST!", w / 2, 187);
            }

            // stats card
            int cx = 40;
            int cw = w - 80;
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(cx, 214, cw, 150, 16, 16);
            g.setColor(Theme.BORDER);
            g.drawRoundRect(cx, 214, cw, 150, 16, 16);
            String[][] rows = {
                    {"DIFFICULTY", r.getDifficulty().toString()},
                    {"KILLS", String.valueOf(r.getKills())},
                    {"TIME", Theme.time(r.getSeconds())},
                    {"SCORE", Theme.fmt(r.getScore())}};
            for (int i = 0; i < rows.length; i++) {
                int y = 244 + i * 34;
                g.setFont(Theme.MONO);
                g.setColor(Theme.MUTED);
                g.drawString(rows[i][0], cx + 20, y);
                g.setFont(Theme.BOLD);
                g.setColor(Theme.TEXT);
                g.drawString(rows[i][1], cx + cw - 20 - g.getFontMetrics().stringWidth(rows[i][1]), y);
            }

            // scrap
            g.setColor(Theme.SURFACE);
            g.fillRoundRect(cx, 380, cw, 86, 16, 16);
            g.setColor(Theme.AMBER.darker());
            g.drawRoundRect(cx, 380, cw, 86, 16, 16);
            g.setFont(Theme.MONO);
            g.setColor(Theme.MUTED);
            center(g, "SCRAP BANKED", w / 2, 404);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 34));
            g.setColor(Theme.AMBER);
            center(g, "+" + Theme.fmt(r.getScrap()), w / 2, 444);
            g.setFont(Theme.SMALL);
            g.setColor(Theme.MUTED);
            center(g, "Bank total: " + Theme.fmt(bank) + "   -   spend it in BUILD", w / 2, 482);
            g.dispose();
        }

        private void center(Graphics2D g, String s, int cx, int y) {
            g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
        }
    }
}
