import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** The one and only window: a phone-sized screen with a tab bar, like the game that inspired it. */
public class MainFrame extends JFrame implements Navigator {
    private final SaveManager saves = new SaveManager("coreguard_save.properties");
    private final ScoreManager scores = new ScoreManager("coreguard_scores.csv");
    private final PlayerProfile profile;

    private final CardLayout layout = new CardLayout();
    private final JPanel cards = new JPanel(layout);
    private final NavBar navBar;
    private final HomePanel home;
    private final FoundryPanel foundry;
    private final CodexPanel codex;
    private final LeaderboardPanel ranks;
    private final SettingsPanel settings;
    private final BattleScreen battle;
    private final ResultPanel result;

    public MainFrame() {
        super("Coreguard");
        profile = saves.load(System.currentTimeMillis());

        home = new HomePanel(this);
        foundry = new FoundryPanel(this);
        codex = new CodexPanel(this);
        ranks = new LeaderboardPanel(this);
        settings = new SettingsPanel(this);
        battle = new BattleScreen(this);
        result = new ResultPanel(this);
        navBar = new NavBar(this::showScreen);

        cards.setBackground(Theme.BG);
        cards.setPreferredSize(new Dimension(480, 612));
        cards.add(home, HOME);
        cards.add(foundry, BUILD);
        cards.add(codex, CODEX);
        cards.add(ranks, RANKS);
        cards.add(settings, SETTINGS);
        cards.add(battle, BATTLE);
        cards.add(result, RESULT);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(cards, BorderLayout.CENTER);
        root.add(navBar, BorderLayout.SOUTH);
        setContentPane(root);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                save();
                dispose();
                System.exit(0);
            }
        });
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        showScreen(HOME);
    }

    @Override
    public void showScreen(String name) {
        boolean tab = HOME.equals(name) || BUILD.equals(name) || CODEX.equals(name)
                || RANKS.equals(name) || SETTINGS.equals(name);
        navBar.setVisible(tab);
        navBar.setSelected(name);
        switch (name) {
            case HOME: home.refresh(); break;
            case BUILD: foundry.refresh(); break;
            case CODEX: codex.refresh(); break;
            case RANKS: ranks.refresh(); break;
            case SETTINGS: settings.refresh(); break;
            default: break;
        }
        layout.show(cards, name);
    }

    @Override
    public void startRun() {
        showScreen(BATTLE);
        battle.startRun();
    }

    @Override
    public void showResult(RunResult r) {
        result.show(r, profile.getScrap());
        showScreen(RESULT);
    }

    @Override
    public void save() { saves.save(profile); }

    @Override
    public PlayerProfile getProfile() { return profile; }

    @Override
    public ScoreManager getScores() { return scores; }

    /** If the vault collected scrap while the game was closed, tell the player and bank it. */
    public void showWelcomeBack() {
        long now = System.currentTimeMillis();
        long away = profile.getSecondsAway(now);
        long pending = profile.getPendingVault(now);
        if (away < 120 || pending < 5) return;

        boolean full = away >= profile.getVaultCapSeconds();
        JOptionPane.showMessageDialog(this,
                "Welcome back, " + profile.getPlayerName() + "!\n\n"
                        + "Your vault collected " + Theme.fmt(pending) + " scrap while you were away\n"
                        + "(" + Theme.duration(Math.min(away, profile.getVaultCapSeconds())) + (full ? ", vault was full" : "") + ").",
                "Offline earnings", JOptionPane.INFORMATION_MESSAGE);
        profile.claimVault(now);
        save();
        home.refresh();
    }
}
