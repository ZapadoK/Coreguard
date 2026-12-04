public class RangeUpgrade extends BaseUpgrade {
    private static final double BONUS = 16;

    public RangeUpgrade() { super("Range", 35, 1.40, 11); }

    @Override protected void applyEffect(Core core) { core.increaseRange(BONUS); }
    @Override public String getDescription() { return "+" + (int) BONUS + " range (bigger attack circle)"; }
}
