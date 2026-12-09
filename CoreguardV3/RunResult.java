/** The summary of one finished run. Immutable. */
public class RunResult {
    private final int wave;
    private final int kills;
    private final int seconds;
    private final int score;
    private final long scrap;
    private final Difficulty difficulty;
    private final boolean destroyed;
    private boolean newBest;

    public RunResult(int wave, int kills, int seconds, int score, long scrap, Difficulty difficulty, boolean destroyed) {
        this.wave = wave;
        this.kills = kills;
        this.seconds = seconds;
        this.score = score;
        this.scrap = scrap;
        this.difficulty = difficulty;
        this.destroyed = destroyed;
    }

    public int getWave() { return wave; }
    public int getKills() { return kills; }
    public int getSeconds() { return seconds; }
    public int getScore() { return score; }
    public long getScrap() { return scrap; }
    public Difficulty getDifficulty() { return difficulty; }
    public boolean isDestroyed() { return destroyed; }
    public boolean isNewBest() { return newBest; }
    public void setNewBest(boolean newBest) { this.newBest = newBest; }
}
