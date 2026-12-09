import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/** Top bar of the battle screen: wave progress, core HP and run counters. */
public class BattleHud extends JComponent {
    private GameEngine engine;

    public BattleHud() {
        setPreferredSize(new Dimension(480, 92));
    }

    public void bind(GameEngine engine) { this.engine = engine; }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int w = getWidth();
        g.setColor(Theme.BG);
        g.fillRect(0, 0, w, getHeight());
        if (engine == null) {
            g.dispose();
            return;
        }
        WaveManager wm = engine.getWaveManager();
        Core core = engine.getCore();

        // row 1: label + wave number
        g.setFont(Theme.MONO);
        g.setColor(Theme.MUTED);
        g.drawString("SIEGE  -  " + engine.getDifficulty().toString().toUpperCase(), 16, 20);
        String waveText = wm.isWaveActive() ? "WAVE " + wm.getWave()
                : "WAVE " + (wm.getWave() + 1) + " IN " + (int) Math.ceil(wm.getIntermissionTimeLeft());
        g.setFont(new Font("SansSerif", Font.BOLD, 17));
        g.setColor(Theme.TEXT);
        g.drawString(waveText, w - 16 - g.getFontMetrics().stringWidth(waveText), 21);

        // wave progress bar
        double progress;
        if (wm.isWaveActive() && wm.getWaveTotal() > 0) {
            int left = engine.getEnemies().size() + wm.getRemainingToSpawn();
            progress = 1 - left / (double) wm.getWaveTotal();
        } else {
            progress = wm.getWave() == 0 ? 0 : 1;
        }
        int bx = 38;
        int bw = w - bx - 16;
        g.setColor(Theme.AMBER);
        g.fillOval(14, 28, 18, 18);
        g.setColor(Theme.BG);
        g.fillOval(19, 33, 8, 8);
        g.setColor(Theme.SURFACE2);
        g.fillRoundRect(bx, 31, bw, 12, 12, 12);
        int fw = (int) (bw * Math.max(0, Math.min(1, progress)));
        if (fw > 4) {
            g.setPaint(new GradientPaint(bx, 0, new Color(255, 140, 70), bx + bw, 0, new Color(255, 205, 110)));
            g.fillRoundRect(bx, 31, fw, 12, 12, 12);
        }
        g.setColor(Theme.alpha(Color.BLACK, 120));
        for (int i = 1; i < 6; i++) g.drawLine(bx + bw * i / 6, 31, bx + bw * i / 6, 43);

        // row 2: HP bar + counters
        double hp = (double) core.getHp() / core.getMaxHp();
        g.setColor(Theme.SURFACE);
        g.fillRoundRect(16, 54, 190, 26, 12, 12);
        Color hc = hp > 0.35 ? new Color(90, 215, 140) : new Color(255, 90, 90);
        g.setPaint(new GradientPaint(0, 56, Theme.lerp(hc, Color.WHITE, 0.15), 0, 78, hc.darker()));
        g.fillRoundRect(18, 56, Math.max(6, (int) (186 * hp)), 22, 10, 10);
        g.setFont(Theme.BOLD);
        g.setColor(Color.WHITE);
        g.drawString("CORE  " + core.getHp() + " / " + core.getMaxHp(), 28, 72);

        counter(g, 228, "SCRAP", Theme.fmt(engine.getScrap()), Theme.AMBER);
        counter(g, 318, "KILLS", String.valueOf(engine.getKills()), Theme.TEXT);
        counter(g, 396, "TIME", Theme.time((long) engine.getElapsed()), Theme.TEXT);
        g.dispose();
    }

    private void counter(Graphics2D g, int x, String label, String value, Color color) {
        g.setFont(Theme.MONO);
        g.setColor(Theme.MUTED);
        g.drawString(label, x, 62);
        g.setFont(Theme.H2);
        g.setColor(color);
        g.drawString(value, x, 80);
    }
}
