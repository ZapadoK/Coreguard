public class FireRateUpgrade extends BaseUpgrade {
    private static final double BONUS = 0.06;
    public FireRateUpgrade() { super("Fire Rate", UpgradeCategory.COMBAT, 40, 1.22, 40); }
    @Override protected void applyEffect(Core core) { core.increaseFireRate(BONUS); }
    @Override public String getDescription() { return "+" + BONUS + " shots per second"; }
}
