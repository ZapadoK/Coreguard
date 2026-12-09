/**
 * Shared level / cost logic for upgrades. apply() is a template method:
 * it checks the level, calls the subclass effect, then levels up.
 */
public abstract class BaseUpgrade implements Upgrade {
    private final String name;
    private final UpgradeCategory category;
    private final int baseCost;
    private final double costGrowth;
    private final int maxLevel;
    private int level = 0;

    protected BaseUpgrade(String name, UpgradeCategory category, int baseCost, double costGrowth, int maxLevel) {
        this.name = name;
        this.category = category;
        this.baseCost = baseCost;
        this.costGrowth = costGrowth;
        this.maxLevel = maxLevel;
    }

    @Override public String getName() { return name; }
    @Override public UpgradeCategory getCategory() { return category; }
    @Override public int getLevel() { return level; }
    @Override public int getMaxLevel() { return maxLevel; }
    @Override public boolean isMaxed() { return level >= maxLevel; }

    @Override
    public int getCostAtLevel(int atLevel) {
        return (int) Math.round(baseCost * Math.pow(costGrowth, atLevel));
    }

    @Override
    public int getCost() { return getCostAtLevel(level); }

    @Override
    public final void apply(Core core) {
        if (isMaxed()) {
            throw new IllegalStateException(name + " is already at max level.");
        }
        applyEffect(core);
        level++;
    }

    @Override
    public void restoreLevel(int newLevel) {
        level = Math.max(0, Math.min(maxLevel, newLevel));
    }

    @Override
    public void applyAllLevels(Core core) {
        for (int i = 0; i < level; i++) applyEffect(core);
    }

    /** Each upgrade type decides what it does to the core (economy upgrades do nothing here). */
    protected abstract void applyEffect(Core core);
}
