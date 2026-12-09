public class CritUpgrade extends BaseUpgrade {
    private static final double BONUS = 0.01;
    public CritUpgrade() { super("Crit Chance", UpgradeCategory.COMBAT, 60, 1.20, 40); }
    @Override protected void applyEffect(Core core) { core.increaseCritChance(BONUS); }
    @Override public String getDescription() { return "+1% chance for double damage"; }
}
