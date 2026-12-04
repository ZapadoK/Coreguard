public class DamageUpgrade extends BaseUpgrade {
    private static final double BONUS = 5;

    public DamageUpgrade() { super("Damage", 40, 1.45, 15); }

    @Override protected void applyEffect(Core core) { core.increaseDamage(BONUS); }
    @Override public String getDescription() { return "+" + (int) BONUS + " damage per shot"; }
}
