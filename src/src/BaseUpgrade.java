/**
 * Shared level / cost logic for upgrades. apply() is a template method:
 * it checks the level, calls the subclass effect, then levels up.
 */
public abstract class BaseUpgrade implements Upgrade {
    private final String name;
    private final int baseCost;
    private final double costGrowth;
    private final int maxLevel;
    private int level = 0;

    protected BaseUpgrade(String name, int baseCost, double costGrowth, int maxLevel) {
        this.name = name;
        this.baseCost = baseCost;
        this.costGrowth = costGrowth;
        this.maxLevel = maxLevel;
    }

    @Override public String getName() { return name; }
    @Override public int getLevel() { return level; }
    @Override public int getMaxLevel() { return maxLevel; }
    @Override public boolean isMaxed() { return level >= maxLevel; }

    @Override
    public int getCost() {
        return (int) Math.round(baseCost * Math.pow(costGrowth, level));
    }

    @Override
    public final void apply(Core core) {
        if (isMaxed()) {
            throw new IllegalStateException(name + " is already at max level.");
        }
        applyEffect(core);
        level++;
    }

    /** Each upgrade type decides what it does to the core. */
    protected abstract void applyEffect(Core core);
}
