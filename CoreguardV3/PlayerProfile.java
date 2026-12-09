/** Everything that is remembered between sessions: scrap, best wave, upgrades, settings, vault timer. */
public class PlayerProfile {
    private static final double BASE_OFFLINE_RATE = 0.05;   // scrap per second at wave 0
    private static final String DEFAULT_NAME = "Commander";

    private final Foundry foundry = new Foundry();
    private long scrap = 0;
    private int bestWave = 0;
    private int runs = 0;
    private long totalKills = 0;
    private long lastClaimMillis;
    private String playerName = DEFAULT_NAME;
    private Difficulty difficulty = Difficulty.NORMAL;
    private boolean shakeEnabled = true;
    private boolean particlesEnabled = true;

    public PlayerProfile(long nowMillis) {
        this.lastClaimMillis = nowMillis;
    }

    // ---- scrap ----
    public void addScrap(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Cannot add a negative amount.");
        scrap += amount;
    }

    public void spend(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Cannot spend a negative amount.");
        if (amount > scrap) throw new IllegalStateException("Not enough scrap.");
        scrap -= amount;
    }

    // ---- offline vault ----
    /** Scrap earned per second while away. Grows with the best wave reached. */
    public double getOfflineRate() {
        return BASE_OFFLINE_RATE * (1 + 0.2 * bestWave) * foundry.getAutoYieldMultiplier();
    }

    public long getVaultCapSeconds() { return (long) (foundry.getVaultHours() * 3600); }

    public long getSecondsAway(long nowMillis) {
        return Math.max(0, (nowMillis - lastClaimMillis) / 1000);
    }

    /** Scrap waiting in the vault (capped by the vault size). */
    public long getPendingVault(long nowMillis) {
        long secs = Math.min(getSecondsAway(nowMillis), getVaultCapSeconds());
        return (long) Math.floor(secs * getOfflineRate());
    }

    public double getVaultFill(long nowMillis) {
        return Math.min(1.0, getSecondsAway(nowMillis) / (double) getVaultCapSeconds());
    }

    /** Moves the vault contents into the bank and restarts the timer. Returns the amount claimed. */
    public long claimVault(long nowMillis) {
        long pending = getPendingVault(nowMillis);
        addScrap(pending);
        lastClaimMillis = nowMillis;
        return pending;
    }

    // ---- runs ----
    /** Banks the scrap from a finished run and updates records. Returns true if it is a new best wave. */
    public boolean recordRun(RunResult result) {
        addScrap(result.getScrap());
        runs++;
        totalKills += result.getKills();
        boolean newBest = result.getWave() > bestWave;
        if (newBest) bestWave = result.getWave();
        return newBest;
    }

    public void resetProgress(long nowMillis) {
        scrap = 0;
        bestWave = 0;
        runs = 0;
        totalKills = 0;
        lastClaimMillis = nowMillis;
        foundry.reset();
    }

    // ---- getters / setters ----
    public Foundry getFoundry() { return foundry; }
    public long getScrap() { return scrap; }
    public int getBestWave() { return bestWave; }
    public int getRuns() { return runs; }
    public long getTotalKills() { return totalKills; }
    public long getLastClaimMillis() { return lastClaimMillis; }
    public String getPlayerName() { return playerName; }
    public Difficulty getDifficulty() { return difficulty; }
    public boolean isShakeEnabled() { return shakeEnabled; }
    public boolean isParticlesEnabled() { return particlesEnabled; }

    public void setPlayerName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        this.playerName = name.trim();
    }

    public void setDifficulty(Difficulty d) { this.difficulty = d == null ? Difficulty.NORMAL : d; }
    public void setShakeEnabled(boolean on) { this.shakeEnabled = on; }
    public void setParticlesEnabled(boolean on) { this.particlesEnabled = on; }

    /** Used only by SaveManager when loading. */
    void restore(long scrap, int bestWave, int runs, long kills, long lastClaim) {
        this.scrap = Math.max(0, scrap);
        this.bestWave = Math.max(0, bestWave);
        this.runs = Math.max(0, runs);
        this.totalKills = Math.max(0, kills);
        this.lastClaimMillis = lastClaim;
    }
}
