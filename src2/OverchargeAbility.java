import java.awt.Color;

/** Overcharge: the core deals double damage for a short time. */
public class OverchargeAbility extends Ability {
    public OverchargeAbility() { super("Overcharge", "E", 25); }

    @Override
    protected void perform(GameEngine engine) {
        engine.getCore().activateOvercharge(6.0);
        engine.announce("OVERCHARGE!", 0.8);
    }

    @Override public Color getColor() { return new Color(255, 170, 60); }
    @Override public String getDescription() { return "Core deals double damage for 6 seconds"; }
}
