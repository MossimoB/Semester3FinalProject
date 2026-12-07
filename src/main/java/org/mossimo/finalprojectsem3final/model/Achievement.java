package org.mossimo.finalprojectsem3final.model;

public enum Achievement {

    // Outcome

    TARGET_REACHED("Target Reached",
            "Finished at or above the target value."),

    BEAT_THE_MARKET("Beat the Market",
            "Returned more than the market index did. This is the one that measures skill."),

    DOUBLED_UP("Doubled Up",
            "Finished with at least twice what you started with."),

    // Strategy

    DIVERSIFIED("Diversified",
            "Held four or more companies at the same time."),

    ALL_IN("All In",
            "Put more than 90% of your account into a single company."),

    BOUGHT_THE_DIP("Bought the Dip",
            "Bought a company while it was down more than 20% from its starting price."),

    DIAMOND_HANDS("Diamond Hands",
            "Held a position through a fall of 25% or more and still finished in profit on it."),

    // Behaviour

    ACTIVE_TRADER("Active Trader",
            "Made twenty or more trades in a single run."),

    PATIENT("Patient",
            "Won with five trades or fewer. Doing less is a strategy."),

    PERFECT_EXIT("Perfect Exit",
            "Sold a company within 5% of its highest price for the run."),

    // Painful

    SURVIVED_THE_CRASH("Survived the Crash",
            "Your account fell more than 20% from its peak and still finished in profit."),

    PAPER_HANDS("Paper Hands",
            "Sold at a loss, and the company recovered above your selling price by the end.");

    private final String displayName;
    private final String description;

    Achievement(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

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
