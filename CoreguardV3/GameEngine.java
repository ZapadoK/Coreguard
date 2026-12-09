import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** The game model for ONE run: owns every object and runs one simulation step at a time. */
public class GameEngine {
    public static final int WORLD_SIZE = 700;
    private static final int MAX_EFFECTS = 450;

    private final Random rng = new Random();
    private final Difficulty difficulty;
    private final double scrapMult;
    private final boolean particlesEnabled;
    private final Core core = new Core(WORLD_SIZE / 2.0, WORLD_SIZE / 2.0);
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Shockwave> shockwaves = new ArrayList<>();
    private final List<Drone> drones = new ArrayList<>();
    private final List<GameObject> effects = new ArrayList<>();
    private final List<Ability> abilities = new ArrayList<>();
    private final WaveManager waveManager = new WaveManager();

    private long scrap = 0;
    private int score = 0;
    private int kills = 0;
    private double elapsed = 0;
    private double shake = 0;
    private double freezeTimer = 0;
    private String banner = "";
    private double bannerTimer = 0;
    private double bannerMax = 1;
    private boolean paused = false;
    private boolean gameOver = false;
    private Enemy focusTarget;

    /** The core gets every permanent upgrade from the Foundry before the run starts. */
    public GameEngine(Difficulty difficulty, Foundry foundry, boolean particlesEnabled) {
        this.difficulty = difficulty;
        this.particlesEnabled = particlesEnabled;
        this.scrapMult = foundry.getYieldMultiplier() * difficulty.getGoldMult();
        foundry.applyTo(core);
        if (difficulty.getStartHpBonus() > 0) {
            core.increaseMaxHp(difficulty.getStartHpBonus());
        }
        // Polymorphism: abilities are held through their abstract type.
        abilities.add(new PulseAbility());
        abilities.add(new FreezeAbility());
        abilities.add(new OverchargeAbility());
    }

    public void update(double dt) {
        if (paused || gameOver) return;

        elapsed += dt;
        shake = Math.max(0, shake - 30 * dt);
        bannerTimer = Math.max(0, bannerTimer - dt);
        core.update(dt);
        for (Ability a : abilities) a.tick(dt);
        waveManager.update(dt, this);

        double enemyDt = freezeTimer > 0 ? dt * 0.2 : dt;
        freezeTimer = Math.max(0, freezeTimer - dt);

        // Polymorphism: update() is called through GameObject references.
        syncDrones();
        updateAll(drones, dt);
        updateAll(enemies, enemyDt);
        fireCore();
        fireDrones();
        updateAll(bullets, dt);
        updateAll(shockwaves, dt);
        for (Shockwave s : shockwaves) s.affect(enemies);

        resolveEnemies();
        updateAll(effects, dt);
        bullets.removeIf(b -> !b.isAlive());
        shockwaves.removeIf(s -> !s.isAlive());
        effects.removeIf(e -> !e.isAlive());
        if (focusTarget != null && !focusTarget.isAlive()) focusTarget = null;
    }

    private void updateAll(List<? extends GameObject> objects, double dt) {
        for (GameObject o : objects) o.update(dt);
    }

    public void drawAll(Graphics2D g) {
        drawList(g, shockwaves);
        core.draw(g);
        drawList(g, drones);
        drawList(g, enemies);
        drawList(g, bullets);
        drawList(g, effects);
    }

    private void drawList(Graphics2D g, List<? extends GameObject> objects) {
        for (GameObject o : objects) o.draw(g);
    }

    private void syncDrones() {
        while (drones.size() < core.getDrones()) {
            drones.add(new Drone(core.getX(), core.getY(), drones.size(), core.getDrones()));
        }
        for (int i = 0; i < drones.size(); i++) drones.get(i).setSlot(i, drones.size());
    }

    private void fireCore() {
        if (!core.canFire()) return;

        List<Enemy> inRange = new ArrayList<>();
        for (Enemy e : enemies) {
            if (e.isAlive() && e.distanceTo(core) - e.getRadius() <= core.getRange()) {
                inRange.add(e);
            }
        }
        if (inRange.isEmpty()) return;

        inRange.sort(Comparator.comparingDouble(e -> e.distanceTo(core)));
        List<Enemy> chosen = new ArrayList<>();
        if (focusTarget != null && inRange.contains(focusTarget)) {
            chosen.add(focusTarget);
        }
        for (Enemy e : inRange) {
            if (chosen.size() >= core.getTargets()) break;
            if (!chosen.contains(e)) chosen.add(e);
        }
        for (Enemy e : chosen) {
            boolean crit = rng.nextDouble() < core.getCritChance();
            double dmg = core.getEffectiveDamage() * (crit ? 2 : 1);
            bullets.add(new Bullet(core.getX(), core.getY(), e, dmg, crit));
        }
        core.resetCooldown();
    }

    private void fireDrones() {
        for (Drone d : drones) {
            if (!d.canFire()) continue;
            Enemy best = null;
            double bestDist = core.getRange();
            for (Enemy e : enemies) {
                double dist = e.distanceTo(d.getX(), d.getY());
                if (e.isAlive() && dist < bestDist) {
                    bestDist = dist;
                    best = e;
                }
            }
            if (best != null) {
                bullets.add(new Bullet(d.getX(), d.getY(), best, core.getEffectiveDamage() * 0.5, false));
                d.resetCooldown();
            }
        }
    }

    private void resolveEnemies() {
        List<Enemy> spawned = new ArrayList<>();
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (e.isDefeated()) {
                int gain = Math.max(1, (int) Math.round(e.getReward() * scrapMult));
                scrap += gain;
                score += (int) Math.round(e.getReward() * 10 * difficulty.getScoreMult());
                kills++;
                spawnBurst(e.getX(), e.getY(), e.getBodyColor(), e.getRadius() >= 14 ? 16 : 9);
                spawnText(e.getX(), e.getY() - e.getRadius() - 4, "+" + gain, Theme.AMBER);
                spawned.addAll(e.onDeath());
                enemies.remove(i);
            } else if (e.touches(core)) {
                core.takeDamage(e.getContactDamage());
                shake = Math.min(14, shake + 4 + e.getContactDamage() * 0.15);
                spawnBurst(e.getX(), e.getY(), new Color(255, 90, 90), 12);
                spawnText(core.getX(), core.getY() - 40, "-" + e.getContactDamage(), new Color(255, 100, 100));
                e.kill();
                enemies.remove(i);
                if (core.isDestroyed()) gameOver = true;
            }
        }
        enemies.addAll(spawned);
    }

    // ---- effects ----
    public void spawnBurst(double x, double y, Color color, int count) {
        if (!particlesEnabled) return;
        for (int i = 0; i < count && effects.size() < MAX_EFFECTS; i++) {
            double a = rng.nextDouble() * Math.PI * 2;
            double speed = 40 + rng.nextDouble() * 170;
            effects.add(new Particle(x, y, Math.cos(a) * speed, Math.sin(a) * speed,
                    0.35 + rng.nextDouble() * 0.4, color, 3 + rng.nextInt(3)));
        }
    }

    public void spawnText(double x, double y, String text, Color color) {
        if (effects.size() < MAX_EFFECTS) effects.add(new FloatingText(x, y, text, color));
    }

    public void announce(String text, double seconds) {
        banner = text;
        bannerTimer = seconds;
        bannerMax = seconds;
    }

    // ---- called by WaveManager / abilities ----
    public void addEnemy(Enemy e) { enemies.add(e); }
    public void addShockwave(Shockwave s) { shockwaves.add(s); }
    public void freezeEnemies(double seconds) { freezeTimer = seconds; }

    public void onWaveCleared(int wave) {
        int bonus = (int) Math.round((10 + wave * 3) * scrapMult);
        scrap += bonus;
        score += wave * 100;
        int healed = (int) Math.round(core.getMaxHp() * core.getWaveRegen());
        if (healed > 0) {
            core.heal(healed);
            spawnText(core.getX(), core.getY() - 44, "+" + healed + " HP", Theme.GOOD);
        }
        announce("WAVE CLEARED  +" + bonus, 1.6);
    }

    // ---- player actions ----

    /** Uses the ability at this index. Returns false if it is recharging. */
    public boolean useAbility(int index) {
        if (index < 0 || index >= abilities.size() || gameOver || paused) return false;
        return abilities.get(index).activate(this);
    }

    /** Click on an enemy to make the core focus its fire on it. */
    public void setFocusAt(double x, double y) {
        Enemy best = null;
        double bestDist = 30;
        for (Enemy e : enemies) {
            double d = e.distanceTo(x, y) - e.getRadius();
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        focusTarget = best;
    }

    public void togglePause() { if (!gameOver) paused = !paused; }
    public void skipIntermission() { waveManager.skipIntermission(); }

    /** The player ended the run on purpose (scrap is still kept). */
    public void abandon() { gameOver = true; }

    // ---- getters ----
    public Core getCore() { return core; }
    public Difficulty getDifficulty() { return difficulty; }
    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    public List<Ability> getAbilities() { return Collections.unmodifiableList(abilities); }
    public WaveManager getWaveManager() { return waveManager; }
    public Enemy getFocusTarget() { return focusTarget; }
    public long getScrap() { return scrap; }
    public int getScore() { return score; }
    public int getKills() { return kills; }
    public double getElapsed() { return elapsed; }
    public double getShake() { return shake; }
    public boolean isFrozen() { return freezeTimer > 0; }
    public String getBanner() { return banner; }
    public double getBannerAlpha() { return bannerTimer <= 0 ? 0 : Math.min(1, bannerTimer / (bannerMax * 0.5)); }
    public boolean isPaused() { return paused; }
    public boolean isGameOver() { return gameOver; }
    public boolean isDestroyed() { return core.isDestroyed(); }
}
