public class RegenUpgrade extends BaseUpgrade {
    private static final double BONUS = 0.01;
    public RegenUpgrade() { super("Wave Repair", UpgradeCategory.DEFENSE, 80, 1.30, 20); }
    @Override protected void applyEffect(Core core) { core.increaseWaveRegen(BONUS); }
    @Override public String getDescription() { return "+1% max HP restored after each wave"; }
}
