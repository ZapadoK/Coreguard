/** What a purchase would cost: how many levels, and the total price. */
public class PurchaseQuote {
    private final int levels;
    private final long cost;
    private final boolean affordable;

    public PurchaseQuote(int levels, long cost, boolean affordable) {
        this.levels = levels;
        this.cost = cost;
        this.affordable = affordable;
    }

    public int getLevels() { return levels; }
    public long getCost() { return cost; }
    public boolean isAffordable() { return affordable; }
}
