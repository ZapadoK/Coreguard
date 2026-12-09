import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.util.Random;
import javax.swing.JPanel;

/** The circular arena. Draws the engine and turns key presses / clicks into player actions. */
public class GamePanel extends JPanel {
    private static final int WORLD = GameEngine.WORLD_SIZE;
    private static final int STAR_COUNT = 70;

    private GameEngine engine;
    private boolean shakeEnabled = true;
    private final Runnable onAction;
    private final Random shakeRng = new Random();
    private final double[] starX = new double[STAR_COUNT];
    private final double[] starY = new double[STAR_COUNT];
    private final double[] starPhase = new double[STAR_COUNT];
    private final long startNanos = System.nanoTime();
    private double scale = 1;
    private double offX = 0;
    private double offY = 0;

    public GamePanel(Runnable onAction) {
        this.onAction = onAction;
        setPreferredSize(new Dimension(480, 464));
        setBackground(Theme.BG);
        setFocusable(true);

        Random r = new Random(7);
        for (int i = 0; i < STAR_COUNT; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double d = Math.sqrt(r.nextDouble()) * 340;
            starX[i] = WORLD / 2.0 + Math.cos(a) * d;
            starY[i] = WORLD / 2.0 + Math.sin(a) * d;
            starPhase[i] = r.nextDouble() * Math.PI * 2;
        }

        // MouseListener: click an enemy to focus fire on it.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (engine != null) engine.setFocusAt((e.getX() - offX) / scale, (e.getY() - offY) / scale);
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
                }
                GamePanel.this.onAction.run();
            }
        });
    }

    public void bind(GameEngine engine, boolean shakeEnabled) {
        this.engine = engine;
        this.shakeEnabled = shakeEnabled;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (engine == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        double t = (System.nanoTime() - startNanos) / 1e9;
        int w = getWidth();
        int h = getHeight();

        scale = Math.min(w, h) / (double) WORLD;
        offX = (w - WORLD * scale) / 2;
        offY = (h - WORLD * scale) / 2;
        AffineTransform screen = g.getTransform();

        g.translate(offX, offY);
        g.scale(scale, scale);
        g.setClip(new Ellipse2D.Double(1, 1, WORLD - 2, WORLD - 2));
        drawArena(g, t);

        double shake = shakeEnabled ? engine.getShake() : 0;
        if (shake > 0.1) {
            g.translate((shakeRng.nextDouble() - 0.5) * shake, (shakeRng.nextDouble() - 0.5) * shake);
        }
        engine.drawAll(g);
        drawFocusMarker(g);
        g.setClip(null);
        g.setTransform(screen);

        // rim of the arena
        g.setColor(new Color(150, 50, 40, 150));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Ellipse2D.Double(offX + 1, offY + 1, WORLD * scale - 2, WORLD * scale - 2));

        if (engine.isFrozen()) {
            g.setColor(new Color(130, 190, 255, 22));
            g.fillRect(0, 0, w, h);
        }
        if (engine.getCore().getHp() < engine.getCore().getMaxHp() * 0.3) {
            int a = (int) (40 + 30 * Math.sin(t * 6));
            g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.7f, new float[]{0.55f, 1f},
                    new Color[]{new Color(255, 0, 0, 0), new Color(255, 30, 30, a)}));
            g.fillRect(0, 0, w, h);
        }
        drawOverlays(g, w, h);
        g.dispose();
    }

    private void drawArena(Graphics2D g, double t) {
        int c = WORLD / 2;
        g.setPaint(new RadialGradientPaint(c, c, 360, new float[]{0f, 1f},
                new Color[]{new Color(24, 22, 26), new Color(8, 8, 11)}));
        g.fillRect(0, 0, WORLD, WORLD);

        // dark concentric bands
        for (int r = 340; r >= 100; r -= 60) {
            g.setColor((r / 60) % 2 == 0 ? new Color(255, 255, 255, 5) : new Color(0, 0, 0, 40));
            g.fillOval(c - r, c - r, r * 2, r * 2);
            g.setColor(new Color(255, 255, 255, 9));
            g.setStroke(new BasicStroke(1f));
            g.drawOval(c - r, c - r, r * 2, r * 2);
        }
        for (int i = 0; i < STAR_COUNT; i++) {
            int a = (int) (50 + 40 * Math.sin(t * 1.4 + starPhase[i]));
            g.setColor(new Color(255, 225, 190, a));
            g.fillRect((int) starX[i], (int) starY[i], 2, 2);
        }
        // spawn ring
        g.setColor(new Color(190, 60, 50, 70));
        g.setStroke(new BasicStroke(3f));
        g.drawOval(c - 346, c - 346, 692, 692);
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

    private void drawOverlays(Graphics2D g, int w, int h) {
        // status tags, top right
        int ty = 8;
        if (engine.isFrozen()) ty = tag(g, "FROZEN", Theme.ICE, w, ty);
        if (engine.getCore().isOvercharged()) ty = tag(g, "OVERCHARGE", Theme.AMBER, w, ty);
        if (engine.getFocusTarget() != null) tag(g, "FOCUS", Theme.ACCENT, w, ty);

        double alpha = engine.getBannerAlpha();
        if (alpha > 0) {
            g.setFont(new Font("SansSerif", Font.BOLD, 34));
            String b = engine.getBanner();
            g.setColor(new Color(0, 0, 0, (int) (150 * alpha)));
            center(g, b, w / 2 + 2, (int) (h * 0.22) + 2);
            g.setColor(new Color(255, 255, 255, (int) (235 * alpha)));
            center(g, b, w / 2, (int) (h * 0.22));
        }

        if (engine.isPaused()) {
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRect(0, 0, w, h);
            g.setColor(Theme.TEXT);
            g.setFont(new Font("SansSerif", Font.BOLD, 40));
            center(g, "PAUSED", w / 2, h / 2);
            g.setFont(Theme.BODY);
            g.setColor(Theme.MUTED);
            center(g, "Press P or tap RESUME", w / 2, h / 2 + 26);
        }
    }

    private int tag(Graphics2D g, String text, Color color, int w, int y) {
        g.setFont(Theme.MONO);
        int tw = g.getFontMetrics().stringWidth(text) + 16;
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(w - tw - 10, y, tw, 22, 8, 8);
        g.setColor(Theme.alpha(color, 200));
        g.drawRoundRect(w - tw - 10, y, tw, 22, 8, 8);
        g.setColor(color);
        g.drawString(text, w - tw - 2, y + 15);
        return y + 28;
    }

    private void center(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
