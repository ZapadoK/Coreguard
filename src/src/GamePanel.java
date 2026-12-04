import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

/** The arena. Draws the engine and turns key presses / clicks into player actions. */
public class GamePanel extends JPanel {
    private GameEngine engine;
    private String lastMessage = "";
    private final Runnable onAction;   // tells the screen to refresh the shop / show messages

    public GamePanel(Runnable onAction) {
        this.onAction = onAction;
        setPreferredSize(new Dimension(GameEngine.WORLD_SIZE, GameEngine.WORLD_SIZE));
        setBackground(Theme.BG);
        setFocusable(true);

        // MouseListener: click an enemy to focus fire on it.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (engine != null) engine.setFocusAt(e.getX(), e.getY());
            }
        });

        // KeyListener: shortcuts.
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (engine == null) return;
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_SPACE) {
                    engine.triggerPulse();
                } else if (key == KeyEvent.VK_P) {
                    engine.togglePause();
                } else if (key == KeyEvent.VK_N) {
                    engine.skipIntermission();
                } else if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_6) {
                    lastMessage = engine.buyUpgrade(key - KeyEvent.VK_1);
                }
                GamePanel.this.onAction.run();
            }
        });
    }

    public String consumeMessage() {
        String m = lastMessage;
        lastMessage = "";
        return m;
    }

    public void bind(GameEngine engine) {
        this.engine = engine;
        this.lastMessage = "";
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (engine == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawBackdrop(g);
        engine.drawAll(g);
        drawFocusMarker(g);
        drawHud(g);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g) {
        int c = GameEngine.WORLD_SIZE / 2;
        g.setStroke(new BasicStroke(1f));
        for (int r = 100; r <= 500; r += 100) {
            g.setColor(new Color(60, 90, 140, 40));
            g.drawOval(c - r, c - r, r * 2, r * 2);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            g.drawLine(c, c, (int) (c + Math.cos(a) * 500), (int) (c + Math.sin(a) * 500));
        }
    }

    private void drawFocusMarker(Graphics2D g) {
        Enemy t = engine.getFocusTarget();
        if (t == null) return;
        int r = t.getRadius() + 7;
        g.setColor(new Color(255, 90, 90));
        g.setStroke(new BasicStroke(2f));
        g.drawOval((int) t.getX() - r, (int) t.getY() - r, r * 2, r * 2);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawHud(Graphics2D g) {
        Core core = engine.getCore();

        // core HP bar
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(14, 14, 204, 20, 8, 8);
        double ratio = (double) core.getHp() / core.getMaxHp();
        g.setColor(ratio > 0.35 ? new Color(90, 230, 140) : new Color(255, 90, 90));
        g.fillRoundRect(16, 16, (int) (200 * ratio), 16, 6, 6);
        g.setColor(Color.WHITE);
        g.setFont(Theme.BOLD);
        g.drawString("Core " + core.getHp() + "/" + core.getMaxHp(), 24, 29);

        // wave label
        WaveManager wm = engine.getWaveManager();
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        String top = wm.isWaveActive() ? "Wave " + wm.getWave()
                : "Wave " + (wm.getWave() + 1) + " in " + (int) Math.ceil(wm.getIntermissionTimeLeft()) + "s";
        center(g, top, GameEngine.WORLD_SIZE / 2, 32);

        g.setFont(Theme.BODY);
        g.setColor(new Color(255, 255, 255, 140));
        center(g, "Click enemy = focus fire   |   SPACE = Shatter Pulse   |   P = pause   |   N = next wave   |   1-6 = buy",
                GameEngine.WORLD_SIZE / 2, GameEngine.WORLD_SIZE - 12);

        if (engine.isPaused()) {
            overlay(g, "PAUSED", "Press P to resume");
        }
    }

    private void overlay(Graphics2D g, String big, String small) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 48));
        center(g, big, GameEngine.WORLD_SIZE / 2, GameEngine.WORLD_SIZE / 2);
        g.setFont(Theme.BODY);
        center(g, small, GameEngine.WORLD_SIZE / 2, GameEngine.WORLD_SIZE / 2 + 30);
    }

    private void center(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
