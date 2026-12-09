/** Economy upgrade: the vault fills faster while you are away. */
public class AutoYieldUpgrade extends BaseUpgrade {
    public static final double BONUS = 0.10;
    public AutoYieldUpgrade() { super("Auto-Yield", UpgradeCategory.ECONOMY, 60, 1.22, 30); }
    @Override protected void applyEffect(Core core) { /* applied to the offline rate by Foundry */ }
    @Override public String getDescription() { return "+10% offline scrap rate"; }
}
