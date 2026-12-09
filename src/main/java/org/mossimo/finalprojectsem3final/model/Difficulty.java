package org.mossimo.finalprojectsem3final.model;

/**
 * How hard the game is
 *
 * <p>Each level changes three things: how much money you start with, how much
 * you need to reach, and how violently the market moves
 *
 *   <p>Level    Start     Target    Gain needed   Volatility
 *   Easy     $10,000   $13,000       +30%      × 0.75  (calmer)
 *   Normal   $10,000   $15,000       +50%      × 1.00
 *   Hard     $10,000   $20,000      +100%      × 1.40  (wilder)
 *
 * <p>Note that Hard is not simply "harder". A 1.4× volatility multiplier makes
 * a +100% run genuinely possible
 */
public enum Difficulty {

    /** Start $10,000, target $13,000, calmer market */
    EASY("Easy",
            10_000.00,
            13_000.00,
            0.75,
            10,
            "A calm market and a modest goal. Good for learning the controls."),

    /** Start $10,000, target $15,000, standard market */
    NORMAL("Normal",
            10_000.00,
            15_000.00,
            1.00,
            10,
            "The standard game. Reach $15,000 in ten trading days."),

    /** Start $10,000, target $20,000, wilder market */
    HARD("Hard",
            10_000.00,
            20_000.00,
            1.40,
            10,
            "A violent market and a doubling target. Timing matters.");

    private final String displayName;
    private final double startingCash;
    private final double targetValue;

    /**
     * Multiplies every company's volatility
     *
     * <p>0.75 makes MedCore's 0.020 become 0.015 and QuantumAI's 0.100 become
     * 0.075. The relative risk between companies is preserved; only the overall
     * intensity changes
     */
    private final double volatilityMultiplier;

    private final int totalDays;
    private final String description;

    Difficulty(String displayName,
               double startingCash,
               double targetValue,
               double volatilityMultiplier,
               int totalDays,
               String description) {
        this.displayName = displayName;
        this.startingCash = startingCash;
        this.targetValue = targetValue;
        this.volatilityMultiplier = volatilityMultiplier;
        this.totalDays = totalDays;
        this.description = description;
    }


    /**
     * The percentage gain the player must achieve to win.
     *
     * <p>requiredGain = (target - start) / start × 100
     */
    public double getRequiredGainPercent() {
        return (targetValue - startingCash) / startingCash * 100.0;
    }

    /** {@return the name shown in the dropdown} */
    public String getDisplayName() {
        return displayName;
    }

    /** {@return the cash the player starts with} */
    public double getStartingCash() {
        return startingCash;
    }

    /** {@return the total value needed to win} */
    public double getTargetValue() {
        return targetValue;
    }

    /** {@return how much every company's volatility is scaled by} */
    public double getVolatilityMultiplier() {
        return volatilityMultiplier;
    }

    /** {@return how many trading days the game lasts} */
    public int getTotalDays() {
        return totalDays;
    }

    /** {@return one sentence describing the level, shown under the dropdown} */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
