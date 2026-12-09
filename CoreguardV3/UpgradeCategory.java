/** Groups upgrades in the Foundry screen. */
public enum UpgradeCategory {
    COMBAT("COMBAT"),
    DEFENSE("DEFENSE"),
    ECONOMY("ECONOMY");

    private final String label;

    UpgradeCategory(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
