public class RangeUpgrade extends BaseUpgrade {
    private static final double BONUS = 3;
    public RangeUpgrade() { super("Range", UpgradeCategory.COMBAT, 30, 1.20, 40); }
    @Override protected void applyEffect(Core core) { core.increaseRange(BONUS); }
    @Override public String getDescription() { return "+" + (int) BONUS + " range (bigger attack circle)"; }
}
