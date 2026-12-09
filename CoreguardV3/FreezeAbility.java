import java.awt.Color;

/** Freeze: enemies crawl at 20% speed for a few seconds. */
public class FreezeAbility extends Ability {
    public FreezeAbility() { super("Freeze", "Q", 20); }

    @Override
    protected void perform(GameEngine engine) {
        engine.freezeEnemies(4.0);
        engine.announce("FREEZE!", 0.8);
    }

    @Override public Color getColor() { return new Color(140, 200, 255); }
    @Override public String getDescription() { return "Slows every enemy to 20% speed for 4 seconds"; }
}
