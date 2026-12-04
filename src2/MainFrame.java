import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** The one and only window. Swaps between the menu, game and leaderboard screens. */
public class MainFrame extends JFrame {
    private static final String MENU = "menu";
    private static final String GAME = "game";
    private static final String BOARD = "board";

    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);
    private final GameScreen gameScreen;
    private final LeaderboardPanel leaderboard;

    public MainFrame() {
        super("Coreguard - Radial Defense");
        ScoreManager scores = new ScoreManager("coreguard_scores.csv");
        gameScreen = new GameScreen(this, scores);
        leaderboard = new LeaderboardPanel(this, scores);

        cards.add(new MenuPanel(this), MENU);
        cards.add(gameScreen, GAME);
        cards.add(leaderboard, BOARD);
        setContentPane(cards);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    public void showMenu() { layout.show(cards, MENU); }

    public void startGame(String playerName, Difficulty difficulty) {
        layout.show(cards, GAME);
        gameScreen.startNewGame(playerName, difficulty);
    }

    public void showLeaderboard() {
        leaderboard.refresh();
        layout.show(cards, BOARD);
    }
}
