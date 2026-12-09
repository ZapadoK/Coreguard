import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;

/**
 * The stationary base in the middle. Attacks everything inside its circular range.
 * All fields are private; changes go through validated methods.
 */
public class Core extends GameObject {
    public static final double MAX_RANGE = 320;
    public static final double MAX_FIRE_RATE = 8;
    public static final double MAX_CRIT = 0.5;
    public static final double MAX_REGEN = 0.3;
    public static final int MAX_TARGETS = 6;
    public static final int MAX_DRONES = 4;

    private int maxHp = 120;
    private int hp = 120;
    private double damage = 12;
    private double range = 150;
    private double fireRate = 1.8;   // shots per second
    private int targets = 1;         // enemies hit per volley
    private double critChance = 0;   // 0.0 - 0.5
    private double waveRegen = 0;    // fraction of max HP restored after each wave
    private int drones = 0;
    private double cooldown = 0;
    private double overchargeTimer = 0;
    private double hitFlash = 0;
    private double time = 0;

    public Core(double x, double y) {
        super(x, y);
    }

    @Override
    public void update(double dt) {
        time += dt;
        cooldown = Math.max(0, cooldown - dt);
        hitFlash = Math.max(0, hitFlash - dt);
        overchargeTimer = Math.max(0, overchargeTimer - dt);
    }

    // ---- firing ----
    public boolean canFire() { return cooldown <= 0; }
    public void resetCooldown() { cooldown = 1.0 / fireRate; }

    // ---- overcharge ----
    public void activateOvercharge(double seconds) {
        if (seconds <= 0) throw new IllegalArgumentException("Duration must be positive.");
        overchargeTimer = seconds;
    }
    public boolean isOvercharged() { return overchargeTimer > 0; }

    /** Damage including the overcharge bonus. */
    public double getEffectiveDamage() { return isOvercharged() ? damage * 2 : damage; }

    // ---- health ----
    public void takeDamage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Damage cannot be negative.");
        hp = Math.max(0, hp - amount);
        hitFlash = 0.25;
        if (hp == 0) kill();
    }

    public void heal(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Heal amount cannot be negative.");
        hp = Math.min(maxHp, hp + amount);
    }

    public boolean isDestroyed() { return hp <= 0; }

    // ---- validated upgrades ----
    public void increaseDamage(double amount) {
        requirePositive(amount);
        damage += amount;
    }

    public void increaseRange(double amount) {
        requirePositive(amount);
        range = Math.min(MAX_RANGE, range + amount);
    }

    public void increaseFireRate(double amount) {
        requirePositive(amount);
        fireRate = Math.min(MAX_FIRE_RATE, fireRate + amount);
    }

    public void increaseCritChance(double amount) {
        requirePositive(amount);
        critChance = Math.min(MAX_CRIT, critChance + amount);
    }

    public void increaseWaveRegen(double amount) {
        requirePositive(amount);
        waveRegen = Math.min(MAX_REGEN, waveRegen + amount);
    }

    public void addTarget() { targets = Math.min(MAX_TARGETS, targets + 1); }
    public void addDrone() { drones = Math.min(MAX_DRONES, drones + 1); }

    public void increaseMaxHp(int amount) {
        requirePositive(amount);
        maxHp += amount;
        hp += amount;
    }

    private void requirePositive(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Upgrade amount must be positive.");
    }

    // ---- getters ----
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public double getDamage() { return damage; }
    public double getRange() { return range; }
    public double getFireRate() { return fireRate; }
    public int getTargets() { return targets; }
    public double getCritChance() { return critChance; }
    public double getWaveRegen() { return waveRegen; }
    public int getDrones() { return drones; }
    public int getRadius() { return 22; }

    @Override
    public void draw(Graphics2D g) {
        int cx = (int) getX();
        int cy = (int) getY();
        boolean charged = isOvercharged();

        // range area + rotating dashed ring
        int r = (int) range;
        g.setColor(new Color(255, 170, 80, 16));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{16f, 10f}, (float) ((time * 22) % 26)));
        g.setColor(charged ? new Color(255, 230, 160, 190) : new Color(255, 176, 80, 150));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);

        // glow
        float glowR = charged ? 82 : 64;
        Color glowColor = charged ? new Color(255, 220, 140, 160) : new Color(255, 170, 70, 135);
        g.setPaint(new RadialGradientPaint(cx, cy, glowR, new float[]{0f, 1f},
                new Color[]{glowColor, Theme.alpha(glowColor, 0)}));
        g.fillOval(cx - (int) glowR, cy - (int) glowR, (int) glowR * 2, (int) glowR * 2);

        // rotating hexagon ring
        int cr = getRadius();
        int hexR = cr + 10;
        int[] hx = new int[6];
        int[] hy = new int[6];
        for (int i = 0; i < 6; i++) {
            double a = time * 0.7 + i * Math.PI / 3;
            hx[i] = (int) (cx + Math.cos(a) * hexR);
            hy[i] = (int) (cy + Math.sin(a) * hexR);
        }
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 225, 180, 150));
        g.drawPolygon(hx, hy, 6);

        // body: amber when healthy, red when hurt
        double hpRatio = (double) hp / maxHp;
        Color body = hitFlash > 0 ? new Color(255, 120, 110)
                : Theme.lerp(new Color(255, 90, 70), new Color(255, 205, 120), hpRatio);
        int pulse = (int) (2 * Math.sin(time * 4));
        int br = cr + pulse;
        g.setPaint(new RadialGradientPaint(new Point2D.Float(cx - 6, cy - 6), br + 6, new float[]{0f, 1f},
                new Color[]{Color.WHITE, body}));
        g.fillOval(cx - br, cy - br, br * 2, br * 2);
        g.setColor(Color.WHITE);
        g.drawOval(cx - cr, cy - cr, cr * 2, cr * 2);

        if (charged) {
            g.setColor(new Color(255, 230, 160, 210));
            g.setStroke(new BasicStroke(3f));
            int o = cr + 17 + (int) (2 * Math.sin(time * 10));
            g.drawOval(cx - o, cy - o, o * 2, o * 2);
        }
        g.setStroke(new BasicStroke(1f));
    }
}
