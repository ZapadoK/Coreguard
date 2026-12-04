public class CritUpgrade extends BaseUpgrade {
    private static final double BONUS = 0.05;

    public CritUpgrade() { super("Crit Chance", 60, 1.5, 9); }

    @Override protected void applyEffect(Core core) { core.increaseCritChance(BONUS); }
    @Override public String getDescription() { return "+5% chance for double damage shots"; }
}
