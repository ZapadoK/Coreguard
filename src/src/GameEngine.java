import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The game model: owns every object and runs one simulation step at a time. */
public class GameEngine {
    public static final int WORLD_SIZE = 700;

    private final Core core = new Core(WORLD_SIZE / 2.0, WORLD_SIZE / 2.0);
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<Shockwave> shockwaves = new ArrayList<>();
    private final List<Upgrade> upgrades = new ArrayList<>();
    private final WaveManager waveManager = new WaveManager();

    private int gold = 60;
    private int score = 0;
    private int kills = 0;
    private boolean paused = false;
    private boolean gameOver = false;
    private Enemy focusTarget;

    public GameEngine() {
        // Polymorphism: every upgrade is held through the Upgrade interface.
        upgrades.add(new DamageUpgrade());
        upgrades.add(new RangeUpgrade());
        upgrades.add(new FireRateUpgrade());
        upgrades.add(new MultiShotUpgrade());
        upgrades.add(new ArmorUpgrade());
        upgrades.add(new RepairUpgrade());
    }

    public void update(double dt) {
        if (paused || gameOver) return;

        core.update(dt);
        waveManager.update(dt, this);

        // Polymorphism: update() is called through GameObject references.
        updateAll(enemies, dt);
        fireCore();
        updateAll(bullets, dt);
        updateAll(shockwaves, dt);
        for (Shockwave s : shockwaves) s.affect(enemies);

        resolveEnemies();
        bullets.removeIf(b -> !b.isAlive());
        shockwaves.removeIf(s -> !s.isAlive());
        if (focusTarget != null && !focusTarget.isAlive()) focusTarget = null;
    }

    private void updateAll(List<? extends GameObject> objects, double dt) {
        for (GameObject o : objects) o.update(dt);
    }

    public void drawAll(Graphics2D g) {
        drawList(g, shockwaves);
        core.draw(g);
        drawList(g, enemies);
        drawList(g, bullets);
    }

    private void drawList(Graphics2D g, List<? extends GameObject> objects) {
        for (GameObject o : objects) o.draw(g);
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
            bullets.add(new Bullet(core.getX(), core.getY(), e, core.getDamage()));
        }
        core.resetCooldown();
    }

    private void resolveEnemies() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (e.isDefeated()) {
                gold += e.getReward();
                score += e.getReward() * 10;
                kills++;
                enemies.remove(i);
            } else if (e.touches(core)) {
                core.takeDamage(e.getContactDamage());
                e.kill();
                enemies.remove(i);
                if (core.isDestroyed()) gameOver = true;
            }
        }
    }

    // ---- called by WaveManager ----
    public void addEnemy(Enemy e) { enemies.add(e); }

    public void onWaveCleared(int wave) {
        gold += 25 + wave * 5;
        score += wave * 100;
    }

    // ---- player actions ----

    /** Tries to buy the upgrade at this index. Returns a message for the player. */
    public String buyUpgrade(int index) {
        if (index < 0 || index >= upgrades.size()) return "No such upgrade.";
        if (gameOver) return "Game over.";
        Upgrade u = upgrades.get(index);
        if (u.isMaxed()) return u.getName() + " is maxed out!";
        if (gold < u.getCost()) return "Not enough gold for " + u.getName() + ".";
        gold -= u.getCost();
        u.apply(core);
        return u.getName() + " upgraded!";
    }

    public boolean triggerPulse() {
        if (gameOver || paused || !core.canPulse()) return false;
        shockwaves.add(new Shockwave(core.getX(), core.getY(), core.getRange() + 60, core.getDamage() * 4));
        core.usePulse();
        return true;
    }

    /** Click on an enemy to make the core focus its fire on it. */
    public void setFocusAt(double x, double y) {
        Enemy best = null;
        double bestDist = 28;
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

    // ---- getters ----
    public Core getCore() { return core; }
    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    public List<Upgrade> getUpgrades() { return Collections.unmodifiableList(upgrades); }
    public WaveManager getWaveManager() { return waveManager; }
    public Enemy getFocusTarget() { return focusTarget; }
    public int getGold() { return gold; }
    public int getScore() { return score; }
    public int getKills() { return kills; }
    public boolean isPaused() { return paused; }
    public boolean isGameOver() { return gameOver; }
}
