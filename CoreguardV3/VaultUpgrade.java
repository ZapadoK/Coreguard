/** Economy upgrade: the vault can hold more hours of offline earnings. */
public class VaultUpgrade extends BaseUpgrade {
    public static final double HOURS = 1;
    public VaultUpgrade() { super("Vault Capacity", UpgradeCategory.ECONOMY, 80, 1.30, 12); }
    @Override protected void applyEffect(Core core) { /* applied to the offline cap by Foundry */ }
    @Override public String getDescription() { return "+1 hour of offline storage"; }
}
