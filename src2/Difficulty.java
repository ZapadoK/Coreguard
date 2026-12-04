/** Difficulty levels. Each one changes enemy toughness, gold, score and starting core HP. */
public enum Difficulty {
    EASY("Easy", 0.75, 1.60, 0.8, 40),
    NORMAL("Normal", 1.00, 1.35, 1.0, 0),
    HARD("Hard", 1.15, 1.10, 1.4, 0);

    private final String label;
    private final double enemyHpMult;
    private final double goldMult;
    private final double scoreMult;
    private final int startHpBonus;

    Difficulty(String label, double enemyHpMult, double goldMult, double scoreMult, int startHpBonus) {
        this.label = label;
        this.enemyHpMult = enemyHpMult;
        this.goldMult = goldMult;
        this.scoreMult = scoreMult;
        this.startHpBonus = startHpBonus;
    }

    public double getEnemyHpMult() { return enemyHpMult; }
    public double getGoldMult() { return goldMult; }
    public double getScoreMult() { return scoreMult; }
    public int getStartHpBonus() { return startHpBonus; }

    @Override
    public String toString() { return label; }
}
