import java.awt.Color;

/** A special move with a cooldown. activate() is a template: check ready, perform, start cooldown. */
public abstract class Ability {
    private final String name;
    private final String keyLabel;
    private final double cooldown;
    private double remaining = 0;

    protected Ability(String name, String keyLabel, double cooldown) {
        this.name = name;
        this.keyLabel = keyLabel;
        this.cooldown = cooldown;
    }

    public void tick(double dt) { remaining = Math.max(0, remaining - dt); }
    public boolean isReady() { return remaining <= 0; }

    public final boolean activate(GameEngine engine) {
        if (!isReady()) return false;
        perform(engine);
        remaining = cooldown;
        return true;
    }

    public String getName() { return name; }
    public double getCooldown() { return cooldown; }
    public String getKeyLabel() { return keyLabel; }
    public int getSecondsLeft() { return (int) Math.ceil(remaining); }
    public double getProgress() { return 1 - remaining / cooldown; }

    /** What the ability does to the game. */
    protected abstract void perform(GameEngine engine);
    public abstract Color getColor();
    public abstract String getDescription();
}
