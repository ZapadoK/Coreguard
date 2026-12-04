import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;

/** The arena. Draws the engine and turns key presses / clicks into player actions. */
public class GamePanel extends JPanel {
    private static final int WORLD = GameEngine.WORLD_SIZE;
    private static final int STAR_COUNT = 90;

    private GameEngine engine;
    private String lastMessage = "";
    private final Runnable onAction;   // tells the screen to refresh the shop / show messages
    private final Random shakeRng = new Random();
    private final double[] starX = new double[STAR_COUNT];
    private final double[] starY = new double[STAR_COUNT];
    private final double[] starPhase = new double[STAR_COUNT];
    private final long startNanos = System.nanoTime();

    public GamePanel(Runnable onAction) {
        this.onAction = onAction;
        setPreferredSize(new Dimension(WORLD, WORLD));
        setBackground(Theme.BG);
        setFocusable(true);

        Random r = new Random(7);
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = r.nextDouble() * WORLD;
            starY[i] = r.nextDouble() * WORLD;
            starPhase[i] = r.nextDouble() * Math.PI * 2;
        }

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
                    engine.useAbility(0);
                } else if (key == KeyEvent.VK_Q) {
                    engine.useAbility(1);
                } else if (key == KeyEvent.VK_E) {
                    engine.useAbility(2);
                } else if (key == KeyEvent.VK_P) {
                    engine.togglePause();
                } else if (key == KeyEvent.VK_N) {
                    engine.skipIntermission();
                } else if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_8) {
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
        double t = (System.nanoTime() - startNanos) / 1e9;

        drawBackdrop(g, t);

        double shake = engine.getShake();
        if (shake > 0.1) {
            g.translate((shakeRng.nextDouble() - 0.5) * shake, (shakeRng.nextDouble() - 0.5) * shake);
        }
        engine.drawAll(g);
        drawFocusMarker(g);
        if (shake > 0.1) {
            g.setTransform(((Graphics2D) g0).getTransform());
        }

        if (engine.isFrozen()) {
            g.setColor(new Color(130, 190, 255, 28));
            g.fillRect(0, 0, WORLD, WORLD);
        }
        if (engine.getCore().getHp() < engine.getCore().getMaxHp() * 0.3) {
            drawDangerVignette(g, t);
        }
        drawHud(g);
        g.dispose();
    }

    private void drawBackdrop(Graphics2D g, double t) {
        int c = WORLD / 2;
        g.setPaint(new RadialGradientPaint(c, c, 520, new float[]{0f, 1f},
                new Color[]{new Color(20, 32, 64), new Color(5, 7, 16)}));
        g.fillRect(0, 0, WORLD, WORLD);

        for (int i = 0; i < STAR_COUNT; i++) {
            int a = (int) (70 + 60 * Math.sin(t * 1.5 + starPhase[i]));
            g.setColor(new Color(200, 220, 255, a));
            g.fillRect((int) starX[i], (int) starY[i], 2, 2);
        }

        g.setStroke(new BasicStroke(1f));
        for (int r = 100; r <= 500; r += 100) {
            g.setColor(new Color(70, 110, 170, 34));
            g.drawOval(c - r, c - r, r * 2, r * 2);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6 + t * 0.03;
            g.setColor(new Color(70, 110, 170, 22));
            g.drawLine(c, c, (int) (c + Math.cos(a) * 500), (int) (c + Math.sin(a) * 500));
        }
    }

    private void drawDangerVignette(Graphics2D g, double t) {
        int a = (int) (40 + 30 * Math.sin(t * 6));
        g.setPaint(new RadialGradientPaint(WORLD / 2f, WORLD / 2f, WORLD * 0.75f, new float[]{0.55f, 1f},
                new Color[]{new Color(255, 0, 0, 0), new Color(255, 30, 30, a)}));
        g.fillRect(0, 0, WORLD, WORLD);
    }

    private void drawFocusMarker(Graphics2D g) {
        Enemy t = engine.getFocusTarget();
        if (t == null) return;
        int r = t.getRadius() + 8;
        int x = (int) t.getX();
        int y = (int) t.getY();
        g.setColor(new Color(255, 90, 90));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.drawLine(x - r - 5, y, x - r + 4, y);
        g.drawLine(x + r - 4, y, x + r + 5, y);
        g.drawLine(x, y - r - 5, x, y - r + 4);
        g.drawLine(x, y + r - 4, x, y + r + 5);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawHud(Graphics2D g) {
        Core core = engine.getCore();

        // core HP bar
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(14, 14, 214, 26, 12, 12);
        double ratio = (double) core.getHp() / core.getMaxHp();
        Color c1 = ratio > 0.35 ? new Color(80, 230, 150) : new Color(255, 90, 90);
        g.setPaint(new GradientPaint(0, 17, c1.brighter(), 0, 37, c1.darker()));
        g.fillRoundRect(17, 17, Math.max(4, (int) (208 * ratio)), 20, 9, 9);
        g.setColor(Color.WHITE);
        g.setFont(Theme.BOLD);
        g.drawString("CORE  " + core.getHp() + " / " + core.getMaxHp(), 26, 32);

        // wave pill
        WaveManager wm = engine.getWaveManager();
        String top;
        String sub;
        if (wm.isWaveActive()) {
            top = "WAVE " + wm.getWave();
            sub = "Enemies: " + (engine.getEnemies().size() + wm.getRemainingToSpawn());
        } else {
            top = "WAVE " + (wm.getWave() + 1) + " IN " + (int) Math.ceil(wm.getIntermissionTimeLeft());
            sub = "Press N to skip";
        }
        g.setColor(new Color(0, 0, 0, 130));
        g.fillRoundRect(WORLD / 2 - 90, 12, 180, 46, 16, 16);
        g.setColor(Theme.ACCENT);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        center(g, top, WORLD / 2, 32);
        g.setColor(new Color(255, 255, 255, 150));
        g.setFont(Theme.SMALL_BOLD);
        center(g, sub, WORLD / 2, 50);

        // timer + difficulty
        int secs = (int) engine.getElapsed();
        g.setColor(new Color(255, 255, 255, 170));
        g.setFont(Theme.SMALL_BOLD);
        String right = engine.getDifficulty() + "   " + (secs / 60) + ":" + String.format("%02d", secs % 60);
        g.drawString(right, WORLD - 14 - g.getFontMetrics().stringWidth(right), 30);

        drawAbilityIcons(g);

        g.setFont(Theme.SMALL_BOLD);
        g.setColor(new Color(255, 255, 255, 110));
        String hint = "Click enemy: focus   P: pause   N: next wave   1-8: buy";
        g.drawString(hint, WORLD - 14 - g.getFontMetrics().stringWidth(hint), WORLD - 14);

        // banner
        double alpha = engine.getBannerAlpha();
        if (alpha > 0) {
            g.setFont(new Font("SansSerif", Font.BOLD, 46));
            g.setColor(new Color(0, 0, 0, (int) (140 * alpha)));
            center(g, engine.getBanner(), WORLD / 2 + 2, 172);
            g.setColor(new Color(255, 255, 255, (int) (235 * alpha)));
            center(g, engine.getBanner(), WORLD / 2, 170);
        }

        if (engine.isPaused()) {
            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(0, 0, WORLD, WORLD);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 52));
            center(g, "PAUSED", WORLD / 2, WORLD / 2);
            g.setFont(Theme.BODY);
            center(g, "Press P to resume", WORLD / 2, WORLD / 2 + 30);
        }
    }

    private void drawAbilityIcons(Graphics2D g) {
        List<Ability> list = engine.getAbilities();
        for (int i = 0; i < list.size(); i++) {
            Ability a = list.get(i);
            int cx = 46 + i * 84;
            int cy = WORLD - 56;
            int r = 22;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillOval(cx - r - 3, cy - r - 3, (r + 3) * 2, (r + 3) * 2);
            Color col = a.getColor();
            g.setStroke(new BasicStroke(4f));
            g.setColor(Theme.alpha(col, a.isReady() ? 255 : 120));
            g.draw(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, 90, -360 * a.getProgress(), Arc2D.OPEN));
            g.setStroke(new BasicStroke(1f));
            g.setFont(Theme.SMALL_BOLD);
            g.setColor(a.isReady() ? Color.WHITE : new Color(255, 255, 255, 110));
            String label = a.isReady() ? a.getKeyLabel().substring(0, Math.min(3, a.getKeyLabel().length())) : String.valueOf(a.getSecondsLeft());
            center(g, label, cx, cy + 4);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.setColor(new Color(255, 255, 255, 150));
            center(g, a.getName(), cx, cy + 40);
        }
    }

    private void center(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
