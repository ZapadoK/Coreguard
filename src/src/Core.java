import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;

/**
 * The stationary base in the middle. Attacks everything inside its circular range.
 * All fields are private; changes go through validated methods.
 */
public class Core extends GameObject {
    public static final double MAX_RANGE = 320;
    public static final double MAX_FIRE_RATE = 8;
    public static final int MAX_TARGETS = 6;
    public static final double PULSE_COOLDOWN = 12;

    private int maxHp = 100;
    private int hp = 100;
    private double damage = 10;
    private double range = 140;
    private double fireRate = 1.5;   // shots per second
    private int targets = 1;         // enemies hit per volley
    private double cooldown = 0;
    private double pulseTimer = 0;
    private double hitFlash = 0;
    private double time = 0;

    public Core(double x, double y) {
        super(x, y);
    }

    @Override
    public void update(double dt) {
        time += dt;
        cooldown = Math.max(0, cooldown - dt);
        pulseTimer = Math.max(0, pulseTimer - dt);
        hitFlash = Math.max(0, hitFlash - dt);
    }

    // ---- firing ----
    public boolean canFire() { return cooldown <= 0; }
    public void resetCooldown() { cooldown = 1.0 / fireRate; }

    // ---- shatter pulse ----
    public boolean canPulse() { return pulseTimer <= 0; }
    public void usePulse() { pulseTimer = PULSE_COOLDOWN; }
    public double getPulseProgress() { return 1 - pulseTimer / PULSE_COOLDOWN; }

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

    public void addTarget() {
        targets = Math.min(MAX_TARGETS, targets + 1);
    }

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
    public int getRadius() { return 22; }

    @Override
    public void draw(Graphics2D g) {
        int cx = (int) getX();
        int cy = (int) getY();

        // range area + ring
        int r = (int) range;
        g.setColor(new Color(90, 200, 255, 22));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(new Color(110, 215, 255, 120));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);

        // glow
        float glowR = 60;
        RadialGradientPaint glow = new RadialGradientPaint(cx, cy, glowR,
                new float[]{0f, 1f},
                new Color[]{new Color(120, 230, 255, 140), new Color(120, 230, 255, 0)});
        g.setPaint(glow);
        g.fillOval(cx - (int) glowR, cy - (int) glowR, (int) glowR * 2, (int) glowR * 2);

        // body
        int cr = getRadius();
        double hpRatio = (double) hp / maxHp;
        Color body = hitFlash > 0 ? new Color(255, 110, 110)
                : new Color((int) (255 - 150 * hpRatio), (int) (90 + 140 * hpRatio), 255);
        g.setColor(body);
        int pulse = (int) (2 * Math.sin(time * 4));
        g.fillOval(cx - cr - pulse, cy - cr - pulse, (cr + pulse) * 2, (cr + pulse) * 2);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(cx - cr, cy - cr, cr * 2, cr * 2);

        // shatter-pulse charge ring
        g.setColor(canPulse() ? new Color(255, 240, 140) : new Color(255, 255, 255, 90));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Arc2D.Double(cx - cr - 7, cy - cr - 7, (cr + 7) * 2, (cr + 7) * 2,
                90, -360 * getPulseProgress(), Arc2D.OPEN));
        g.setStroke(new BasicStroke(1f));
    }
}
