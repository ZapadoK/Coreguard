public class ArmorUpgrade extends BaseUpgrade {
    private static final int BONUS = 30;

    public ArmorUpgrade() { super("Core Armor", 45, 1.45, 12); }

    @Override protected void applyEffect(Core core) { core.increaseMaxHp(BONUS); }
    @Override public String getDescription() { return "+" + BONUS + " max core HP"; }
}
