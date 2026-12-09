public class DamageUpgrade extends BaseUpgrade {
    private static final double BONUS = 1.5;
    public DamageUpgrade() { super("Core Damage", UpgradeCategory.COMBAT, 25, 1.22, 50); }
    @Override protected void applyEffect(Core core) { core.increaseDamage(BONUS); }
    @Override public String getDescription() { return "+" + BONUS + " damage per shot"; }
}
