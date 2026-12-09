import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The permanent upgrade tree. Levels are kept between runs and saved to disk. */
public class Foundry {
    private static final double BASE_VAULT_HOURS = 2;

    private final List<Upgrade> upgrades = new ArrayList<>();

    public Foundry() {
        // Polymorphism: every upgrade is held through the Upgrade interface.
        upgrades.add(new DamageUpgrade());
        upgrades.add(new FireRateUpgrade());
        upgrades.add(new RangeUpgrade());
        upgrades.add(new MultiShotUpgrade());
        upgrades.add(new CritUpgrade());
        upgrades.add(new DroneUpgrade());
        upgrades.add(new ArmorUpgrade());
        upgrades.add(new RegenUpgrade());
        upgrades.add(new YieldUpgrade());
        upgrades.add(new AutoYieldUpgrade());
        upgrades.add(new VaultUpgrade());
    }

    public List<Upgrade> getUpgrades() { return Collections.unmodifiableList(upgrades); }

    /** Works out what buying with this mode would cost, without spending anything. */
    public PurchaseQuote quote(int index, BuyMode mode, long scrap) {
        Upgrade u = upgrades.get(index);
        int wanted = Math.min(mode.getLevels(), u.getMaxLevel() - u.getLevel());
        if (wanted <= 0) return new PurchaseQuote(0, 0, false);

        long total = 0;
        int levels = 0;
        for (int i = 0; i < wanted; i++) {
            long next = u.getCostAtLevel(u.getLevel() + i);
            if (mode == BuyMode.MAX && total + next > scrap) break;
            total += next;
            levels++;
        }
        if (levels == 0) {   // MAX but cannot afford even one: show the price of one level
            return new PurchaseQuote(1, u.getCost(), false);
        }
        return new PurchaseQuote(levels, total, total <= scrap);
    }

    /** Buys upgrades and spends scrap from the profile. Returns how many levels were bought. */
    public int buy(int index, BuyMode mode, PlayerProfile profile) {
        PurchaseQuote q = quote(index, mode, profile.getScrap());
        if (q.getLevels() == 0 || !q.isAffordable()) return 0;
        profile.spend(q.getCost());
        Upgrade u = upgrades.get(index);
        Core scratch = new Core(0, 0);
        for (int i = 0; i < q.getLevels(); i++) u.apply(scratch);
        return q.getLevels();
    }

    /** Gives a fresh core all the permanent upgrades. */
    public void applyTo(Core core) {
        for (Upgrade u : upgrades) u.applyAllLevels(core);
    }

    /** A core with all upgrades, used only to display stats. */
    public Core buildPreviewCore() {
        Core c = new Core(0, 0);
        applyTo(c);
        return c;
    }

    // ---- economy numbers ----
    public double getYieldMultiplier() { return 1 + YieldUpgrade.BONUS * levelOf(YieldUpgrade.class); }
    public double getAutoYieldMultiplier() { return 1 + AutoYieldUpgrade.BONUS * levelOf(AutoYieldUpgrade.class); }
    public double getVaultHours() { return BASE_VAULT_HOURS + VaultUpgrade.HOURS * levelOf(VaultUpgrade.class); }

    private int levelOf(Class<? extends Upgrade> type) {
        for (Upgrade u : upgrades) {
            if (type.isInstance(u)) return u.getLevel();
        }
        return 0;
    }

    public int getTotalLevels() {
        int sum = 0;
        for (Upgrade u : upgrades) sum += u.getLevel();
        return sum;
    }

    // ---- saving ----
    public Map<String, Integer> getLevels() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Upgrade u : upgrades) map.put(u.getName(), u.getLevel());
        return map;
    }

    public void setLevels(Map<String, Integer> levels) {
        for (Upgrade u : upgrades) {
            Integer lv = levels.get(u.getName());
            u.restoreLevel(lv == null ? 0 : lv);
        }
    }

    public void reset() {
        for (Upgrade u : upgrades) u.restoreLevel(0);
    }
}
