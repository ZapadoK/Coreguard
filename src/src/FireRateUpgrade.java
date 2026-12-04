public class FireRateUpgrade extends BaseUpgrade {
    private static final double BONUS = 0.4;

    public FireRateUpgrade() { super("Fire Rate", 50, 1.50, 14); }

    @Override protected void applyEffect(Core core) { core.increaseFireRate(BONUS); }
    @Override public String getDescription() { return "+" + BONUS + " shots per second"; }
}
