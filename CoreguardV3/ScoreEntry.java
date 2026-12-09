/** One leaderboard row. Immutable and validated. */
public class ScoreEntry implements Comparable<ScoreEntry> {
    private final String name;
    private final int score;
    private final int wave;

    public ScoreEntry(String name, int score, int wave) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (score < 0 || wave < 0) {
            throw new IllegalArgumentException("Score and wave cannot be negative.");
        }
        this.name = name.trim();
        this.score = score;
        this.wave = wave;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public int getWave() { return wave; }

    /** Highest score first. */
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, score);
    }
}
