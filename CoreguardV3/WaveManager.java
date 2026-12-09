import java.util.Random;

/** Decides when waves start and which enemies spawn around the core. */
public class WaveManager {
    private static final double FIRST_DELAY = 4.0;
    private static final double INTERMISSION = 6.0;
    private static final double SPAWN_RADIUS = 352;   // right at the edge of the circular arena
    private static final int BOSS_EVERY = 10;

    private final Random rng = new Random();
    private int wave = 0;
    private int waveTotal = 0;
    private int remainingToSpawn = 0;
    private double spawnTimer = 0;
    private double spawnInterval = 1.5;
    private double intermissionTimer = FIRST_DELAY;
    private boolean waveActive = false;
    private boolean bossPending = false;

    public void update(double dt, GameEngine engine) {
        if (!waveActive) {
            intermissionTimer -= dt;
            if (intermissionTimer <= 0) startWave(engine);
            return;
        }
        if (remainingToSpawn > 0) {
            spawnTimer -= dt;
            if (spawnTimer <= 0) {
                engine.addEnemy(createEnemy(engine));
                remainingToSpawn--;
                spawnTimer = spawnInterval;
            }
        } else if (engine.getEnemies().isEmpty()) {
            waveActive = false;
            intermissionTimer = INTERMISSION;
            engine.onWaveCleared(wave);
        }
    }

    private void startWave(GameEngine engine) {
        wave++;
        waveActive = true;
        bossPending = wave % BOSS_EVERY == 0;
        remainingToSpawn = 4 + wave * 2 + (bossPending ? 1 : 0);
        waveTotal = remainingToSpawn;
        spawnInterval = Math.max(0.5, 1.5 - 0.05 * wave);
        spawnTimer = 0;
        engine.announce(bossPending ? "BOSS WAVE " + wave : "WAVE " + wave, 2.0);
    }

    /** Skip the break between waves. */
    public void skipIntermission() {
        if (!waveActive) intermissionTimer = 0;
    }

    /** Spawns on a random angle around the core, so enemies arrive from every side. */
    private Enemy createEnemy(GameEngine engine) {
        double angle = rng.nextDouble() * Math.PI * 2;
        double cx = engine.getCore().getX();
        double cy = engine.getCore().getY();
        double x = cx + Math.cos(angle) * SPAWN_RADIUS;
        double y = cy + Math.sin(angle) * SPAWN_RADIUS;
        double w = wave - 1;
        double scale = (1 + 0.12 * w + 0.008 * w * w) * engine.getDifficulty().getEnemyHpMult();

        if (bossPending) {
            bossPending = false;
            return new Boss(x, y, cx, cy, scale);
        }
        double roll = rng.nextDouble();
        double tankChance = wave >= 7 ? Math.min(0.20, 0.04 * (wave - 6)) : 0;
        double splitChance = wave >= 5 ? Math.min(0.18, 0.04 * (wave - 4)) : 0;
        double runnerChance = wave >= 3 ? Math.min(0.30, 0.08 * (wave - 2)) : 0;
        if (roll < tankChance) return new Tank(x, y, cx, cy, scale);
        if (roll < tankChance + splitChance) return new Splitter(x, y, cx, cy, scale);
        if (roll < tankChance + splitChance + runnerChance) return new Runner(x, y, cx, cy, scale);
        return new Grunt(x, y, cx, cy, scale);
    }

    public int getWave() { return wave; }
    public int getWaveTotal() { return waveTotal; }
    public boolean isWaveActive() { return waveActive; }
    public int getRemainingToSpawn() { return remainingToSpawn; }
    public double getIntermissionTimeLeft() { return Math.max(0, intermissionTimer); }
}
