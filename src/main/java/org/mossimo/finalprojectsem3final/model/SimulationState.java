package org.mossimo.finalprojectsem3final.model;

/**
 * Where a game is in its life cycle, and what the player is allowed to do in
 * each state
 */
public enum SimulationState {

    /** Built but never played. The clock has not moved */
    NOT_STARTED("Ready"),

    /** Time is passing and prices are moving */
    RUNNING("Running"),


    /** Time is stopped. The player can still trade at the frozen prices */
    PAUSED("Paused"),


    /** The last day is over. No more ticks, no more trading */
    FINISHED("Finished");

    private final String displayName;

    SimulationState(String displayName) {
        this.displayName = displayName;
    }

    /** {@return true if pressing Play should do something} */
    public boolean canStart() {
        return this == NOT_STARTED || this == PAUSED;
    }

    /** {@return true if pressing Pause should do something} */
    public boolean canPause() {
        return this == RUNNING;
    }

    /** {@return true if the clock should advance on the next tick} */
    public boolean isTicking() {
        return this == RUNNING;
    }


    /** {@return true if the player is allowed to trade} */
    public boolean canTrade() {
        return this != FINISHED;
    }

    /** {@return true once the game is over and the results screen should appear} */
    public boolean isOver() {
        return this == FINISHED;
    }

    /** {@return the word shown next to the clock, for example Paused} */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
