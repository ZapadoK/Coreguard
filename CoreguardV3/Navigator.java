/** What the screens may ask the main window to do. (Keeps the screens independent of MainFrame.) */
public interface Navigator {
    String HOME = "home";
    String BUILD = "build";
    String CODEX = "codex";
    String RANKS = "ranks";
    String SETTINGS = "settings";
    String BATTLE = "battle";
    String RESULT = "result";

    void showScreen(String name);
    void startRun();
    void showResult(RunResult result);
    void save();
    PlayerProfile getProfile();
    ScoreManager getScores();
}
