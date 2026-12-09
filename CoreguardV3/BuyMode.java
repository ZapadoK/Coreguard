/** How many levels one click in the Foundry buys. */
public enum BuyMode {
    X1("x1", 1),
    X10("x10", 10),
    MAX("MAX", Integer.MAX_VALUE);

    private final String label;
    private final int levels;

    BuyMode(String label, int levels) {
        this.label = label;
        this.levels = levels;
    }

    public int getLevels() { return levels; }

    @Override
    public String toString() { return label; }
}
