import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Collections;
import java.util.List;

/**
 * Abstract enemy. Walks in a straight line toward the core.
 * Subclasses decide how they look, how fast they really move, how they take damage and what happens when they die.
 */
public abstract class Enemy extends GameObject {
    private final double maxHp;
    private double hp;
    private final double baseSpeed;
    private final int reward;
    private final int contactDamage;
    private final int radius;
    private final double targetX;
    private final double targetY;
    private double age;

    protected Enemy(double x, double y, double targetX, double targetY,
                    double maxHp, double baseSpeed, int reward, int contactDamage, int radius) {
        super(x, y);
        if (maxHp <= 0 || baseSpeed <= 0 || radius <= 0) {
            throw new IllegalArgumentException("Enemy stats must be positive.");
        }
        this.targetX = targetX;
        this.targetY = targetY;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseSpeed = baseSpeed;
        this.reward = reward;
        this.contactDamage = contactDamage;
        this.radius = radius;
    }

    /** Damage is validated; HP can never go below 0. Subclasses may override (e.g. armor). */
    public void takeDamage(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }
        hp = Math.max(0, hp - amount);
        if (hp <= 0) {
            kill();
        }
    }

    /** True when killed by the player (as opposed to reaching the core). */
    public boolean isDefeated() { return hp <= 0; }

    /** Enemies spawned when this one dies. Subclasses (e.g. Splitter) override this. */
    public List<Enemy> onDeath() { return Collections.emptyList(); }

    /** Speed right now. Subclasses override this to move in their own way. */
    protected double getCurrentSpeed() { return baseSpeed; }

    @Override
    public void update(double dt) {
        age += dt;
        double dx = targetX - getX();
        double dy = targetY - getY();
        double dist = Math.hypot(dx, dy);
        if (dist > 0.001) {
            double step = getCurrentSpeed() * dt;
            setPosition(getX() + dx / dist * step, getY() + dy / dist * step);
        }
    }

    public boolean touches(Core core) {
        return distanceTo(core) <= radius + core.getRadius();
    }

    protected double getHeading() {
        return Math.atan2(targetY - getY(), targetX - getX());
    }

    protected double getTargetX() { return targetX; }
    protected double getTargetY() { return targetY; }
    protected double getAge() { return age; }
    protected double getHpRatio() { return hp / maxHp; }
    protected double getBaseSpeed() { return baseSpeed; }

    /** Soft colored halo under the enemy. */
    protected void drawGlow(Graphics2D g) {
        Color c = getBodyColor();
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
        int r = (int) (radius * 1.9);
        g.fillOval((int) getX() - r, (int) getY() - r, r * 2, r * 2);
    }

    protected void drawHealthBar(Graphics2D g) {
        if (hp >= maxHp) return;
        int w = radius * 2;
        int bx = (int) getX() - radius;
        int by = (int) getY() - radius - 8;
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(bx, by, w, 4);
        g.setColor(new Color(90, 230, 120));
        g.fillRect(bx, by, (int) (w * getHpRatio()), 4);
    }

    public double getHp() { return hp; }
    public double getMaxHp() { return maxHp; }
    public int getReward() { return reward; }
    public int getContactDamage() { return contactDamage; }
    public int getRadius() { return radius; }

    /** Name shown in the game, e.g. "Grunt". */
    public abstract String getTypeName();

    /** Main color, also used for the explosion when it dies. */
    public abstract Color getBodyColor();
}
