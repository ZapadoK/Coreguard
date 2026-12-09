/** What every Foundry upgrade must be able to do (the "what", not the "how"). */
public interface Upgrade {
    String getName();
    String getDescription();
    UpgradeCategory getCategory();
    int getCost();
    int getCostAtLevel(int level);
    int getLevel();
    int getMaxLevel();
    boolean isMaxed();

    /** Buys one level and applies its effect to the given core. */
    void apply(Core core);

    /** Used when loading a save: sets the level without applying anything. */
    void restoreLevel(int level);

    /** Re-applies every owned level to a fresh core at the start of a run. */
    void applyAllLevels(Core core);
}
