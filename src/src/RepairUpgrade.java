/** A repair kit: never maxes out and always costs the same. */
public class RepairUpgrade extends BaseUpgrade {
    private static final int HEAL = 40;
    private static final int COST = 30;

    public RepairUpgrade() { super("Repair", COST, 1.0, Integer.MAX_VALUE); }

    @Override public int getCost() { return COST; }
    @Override protected void applyEffect(Core core) { core.heal(HEAL); }
    @Override public String getDescription() { return "Restore " + HEAL + " core HP"; }
}
