import java.awt.Color;

/** Shatter Pulse: a shockwave ring that damages everything it crosses. */
public class PulseAbility extends Ability {
    public PulseAbility() { super("Shatter Pulse", "SPACE", 12); }

    @Override
    protected void perform(GameEngine engine) {
        Core c = engine.getCore();
        engine.addShockwave(new Shockwave(c.getX(), c.getY(), c.getRange() + 60, c.getEffectiveDamage() * 4));
        engine.announce("SHATTER PULSE", 0.8);
    }

    @Override public Color getColor() { return new Color(120, 230, 255); }
    @Override public String getDescription() { return "Ring blast that hits every enemy it crosses (4x damage)"; }
}
