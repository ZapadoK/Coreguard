/** What every shop upgrade must be able to do (the "what", not the "how"). */
public interface Upgrade {
    String getName();
    String getDescription();
    int getCost();
    int getLevel();
    int getMaxLevel();
    boolean isMaxed();
    void apply(Core core);
}
