package org.mossimo.finalprojectsem3final.model;

/**
 * The twelve achievements a player can earn in one game
 *
 * <p>They are grouped into outcome, strategy, behaviour and painful ones.
 * {@link org.mossimo.finalprojectsem3final.util.AchievementChecker} decides
 * which ones were earned
 */
public enum Achievement {

    // Outcome

    /** Finished at or above the target */
    TARGET_REACHED("Target Reached",
            "Finished at or above the target value."),

    /** Returned more than the market index */
    BEAT_THE_MARKET("Beat the Market",
            "Returned more than the market index did. This is the one that measures skill."),

    /** Finished with at least double the starting cash */
    DOUBLED_UP("Doubled Up",
            "Finished with at least twice what you started with."),

    // Strategy

    /** Held four or more companies at once */
    DIVERSIFIED("Diversified",
            "Held four or more companies at the same time."),

    /** Had more than 90% of the account in one company */
    ALL_IN("All In",
            "Put more than 90% of your account into a single company."),

    /** Bought a company more than 20% below its starting price */
    BOUGHT_THE_DIP("Bought the Dip",
            "Bought a company while it was down more than 20% from its starting price."),

    /** Held through a 25% fall and still made a profit */
    DIAMOND_HANDS("Diamond Hands",
            "Held a position through a fall of 25% or more and still finished in profit on it."),

    // Behaviour

    /** Made twenty or more trades */
    ACTIVE_TRADER("Active Trader",
            "Made twenty or more trades in a single run."),

    /** Won with five trades or fewer */
    PATIENT("Patient",
            "Won with five trades or fewer. Doing less is a strategy."),

    /** Sold within 5% of a company's highest price */
    PERFECT_EXIT("Perfect Exit",
            "Sold a company within 5% of its highest price for the run."),

    // Painful

    /** Account fell 20% from its peak and still finished in profit */
    SURVIVED_THE_CRASH("Survived the Crash",
            "Your account fell more than 20% from its peak and still finished in profit."),

    /** Sold at a loss and the price recovered afterwards */
    PAPER_HANDS("Paper Hands",
            "Sold at a loss, and the company recovered above your selling price by the end.");

    private final String displayName;
    private final String description;

    Achievement(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /** {@return the short title shown on the results screen} */
    public String getDisplayName() {
        return displayName;
    }

    /** {@return one sentence explaining how it is earned} */
    public String getDescription() {
        return description;
    }

    /**
     * True is this is one the player would rather not have.
     * @return
     */
    public boolean isUnflattering() {
        return this == PAPER_HANDS;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
