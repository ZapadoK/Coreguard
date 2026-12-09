import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** One run: HUD on top, the arena in the middle, action buttons at the bottom, plus the game loop. */
public class BattleScreen extends JPanel {
    private final Navigator nav;
    private final BattleHud hud = new BattleHud();
    private final GamePanel gamePanel;
    private final ActionBar actionBar;
    private final Timer loop;
    private GameEngine engine;
    private long lastTick;

    public BattleScreen(Navigator nav) {
        super(new BorderLayout());
        this.nav = nav;
        setBackground(Theme.BG);

        gamePanel = new GamePanel(this::onPlayerAction);
        actionBar = new ActionBar(
                i -> { if (engine != null) engine.useAbility(i); gamePanel.requestFocusInWindow(); },
                () -> { if (engine != null) engine.togglePause(); gamePanel.requestFocusInWindow(); },
                () -> { if (engine != null) engine.skipIntermission(); gamePanel.requestFocusInWindow(); },
                this::endRunPressed);
        add(hud, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(actionBar, BorderLayout.SOUTH);

        loop = new Timer(16, this::tick);
    }

    /** Starts a fresh run using the permanent upgrades from the profile. */
    public void startRun() {
        PlayerProfile p = nav.getProfile();
        engine = new GameEngine(p.getDifficulty(), p.getFoundry(), p.isParticlesEnabled());
        gamePanel.bind(engine, p.isShakeEnabled());
        hud.bind(engine);
        actionBar.refresh(engine);
        lastTick = System.nanoTime();
        loop.start();
        SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
    }

    private void onPlayerAction() {
        actionBar.refresh(engine);
    }

    private void tick(ActionEvent e) {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastTick) / 1_000_000_000.0);
        lastTick = now;

        engine.update(dt);
        actionBar.refresh(engine);
        hud.repaint();
        gamePanel.repaint();

        if (engine.isGameOver()) finishRun();
    }

    private void endRunPressed() {
        if (engine == null || engine.isGameOver()) return;
        boolean wasPaused = engine.isPaused();
        if (!wasPaused) engine.togglePause();
        int ok = JOptionPane.showConfirmDialog(this,
                "End this run now? You keep the scrap you collected.", "End run",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            if (engine.isPaused()) engine.togglePause();
            engine.abandon();
            finishRun();
        } else if (!wasPaused && engine.isPaused()) {
            engine.togglePause();
        }
        gamePanel.requestFocusInWindow();
    }

    private void finishRun() {
        loop.stop();
        PlayerProfile p = nav.getProfile();
        RunResult result = new RunResult(engine.getWaveManager().getWave(), engine.getKills(),
                (int) engine.getElapsed(), engine.getScore(), engine.getScrap(), engine.getDifficulty(), engine.isDestroyed());
        result.setNewBest(p.recordRun(result));

        if (result.getScore() > 0) {
            try {
                nav.getScores().save(new ScoreEntry(p.getPlayerName(), result.getScore(), result.getWave()));
            } catch (IllegalArgumentException ex) {
                System.err.println("Score not saved: " + ex.getMessage());
            }
        }
        nav.save();
        nav.showResult(result);
    }
}
