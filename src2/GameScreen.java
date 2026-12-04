import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Game window content: arena on the left, shop on the right, plus the game loop. */
public class GameScreen extends JPanel {
    private final MainFrame frame;
    private final ScoreManager scores;
    private final GamePanel gamePanel;
    private final ShopPanel shopPanel;
    private final Timer loop;
    private GameEngine engine;
    private String playerName = "Player";
    private Difficulty difficulty = Difficulty.NORMAL;
    private long lastTick;

    public GameScreen(MainFrame frame, ScoreManager scores) {
        super(new BorderLayout());
        this.frame = frame;
        this.scores = scores;

        gamePanel = new GamePanel(this::onPlayerAction);
        shopPanel = new ShopPanel(
                () -> { if (engine != null) engine.skipIntermission(); gamePanel.requestFocusInWindow(); },
                () -> { if (engine != null) engine.togglePause(); gamePanel.requestFocusInWindow(); },
                this::quitToMenu);
        add(gamePanel, BorderLayout.CENTER);
        add(shopPanel, BorderLayout.EAST);

        loop = new Timer(16, this::tick);
    }

    public void startNewGame(String name, Difficulty difficulty) {
        this.playerName = name;
        this.difficulty = difficulty;
        engine = new GameEngine(difficulty);
        gamePanel.bind(engine);
        shopPanel.bind(engine);
        lastTick = System.nanoTime();
        loop.start();
        SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
    }

    private void onPlayerAction() {
        String msg = gamePanel.consumeMessage();
        if (!msg.isEmpty()) shopPanel.setMessage(msg);
        shopPanel.refresh();
    }

    private void tick(ActionEvent e) {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastTick) / 1_000_000_000.0);
        lastTick = now;

        engine.update(dt);
        shopPanel.refresh();
        gamePanel.repaint();

        if (engine.isGameOver()) {
            loop.stop();
            handleGameOver();
        }
    }

    private void handleGameOver() {
        int wave = engine.getWaveManager().getWave();
        boolean saved;
        try {
            saved = scores.save(new ScoreEntry(playerName, engine.getScore(), wave));
        } catch (IllegalArgumentException ex) {
            saved = false;
        }
        int secs = (int) engine.getElapsed();
        String text = "The core was destroyed!\n\nDifficulty: " + difficulty
                + "\nWave reached: " + wave
                + "\nScore: " + engine.getScore()
                + "\nKills: " + engine.getKills()
                + "\nTime survived: " + (secs / 60) + ":" + String.format("%02d", secs % 60)
                + (saved ? "" : "\n\n(Could not save your score.)");
        Object[] options = {"Play Again", "Main Menu"};
        int choice = JOptionPane.showOptionDialog(this, text, "Game Over",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            startNewGame(playerName, difficulty);
        } else {
            frame.showMenu();
        }
    }

    private void quitToMenu() {
        loop.stop();
        frame.showMenu();
    }
}
