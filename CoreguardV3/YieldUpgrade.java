/** Economy upgrade: more scrap from every run. Its effect lives in Foundry, not in the Core. */
public class YieldUpgrade extends BaseUpgrade {
    public static final double BONUS = 0.08;
    public YieldUpgrade() { super("Scrap Yield", UpgradeCategory.ECONOMY, 40, 1.22, 30); }
    @Override protected void applyEffect(Core core) { /* applied to run rewards by Foundry */ }
    @Override public String getDescription() { return "+8% scrap from runs"; }
}
