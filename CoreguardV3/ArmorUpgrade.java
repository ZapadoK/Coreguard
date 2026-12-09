public class ArmorUpgrade extends BaseUpgrade {
    private static final int BONUS = 12;
    public ArmorUpgrade() { super("Core Integrity", UpgradeCategory.DEFENSE, 25, 1.20, 40); }
    @Override protected void applyEffect(Core core) { core.increaseMaxHp(BONUS); }
    @Override public String getDescription() { return "+" + BONUS + " max core HP"; }
}
