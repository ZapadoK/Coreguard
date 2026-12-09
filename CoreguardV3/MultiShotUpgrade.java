public class MultiShotUpgrade extends BaseUpgrade {
    public MultiShotUpgrade() { super("Multi-Shot", UpgradeCategory.COMBAT, 300, 2.2, Core.MAX_TARGETS - 1); }
    @Override protected void applyEffect(Core core) { core.addTarget(); }
    @Override public String getDescription() { return "+1 enemy targeted per volley"; }
}
