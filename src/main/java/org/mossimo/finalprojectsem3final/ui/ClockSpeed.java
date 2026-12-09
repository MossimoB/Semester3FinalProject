package org.mossimo.finalprojectsem3final.ui;

/**
 * The four speeds the simulation clock can run at. At 1x one simulated hour
 * passes every second
 */
public enum ClockSpeed {

    /** One simulated hour per second */
    NORMAL(1.0, "1x"),
    /** Two simulated hours per second */
    FAST(2.0, "2x"),
    /** Four simulated hours per second */
    FASTER(4.0, "4x"),
    /** Ten simulated hours per second */
    TURBO(10.0, "10x");

    private final double multiplier;
    private final String label;

    ClockSpeed(double multiplier, String label) {
        this.multiplier = multiplier;
        this.label = label;
    }

    /** {@return the next speed, wrapping from 10x back to 1x} */
    public ClockSpeed next() {
        ClockSpeed[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    /** {@return real seconds per simulated hour at this speed} */
    public double getSecondsPerTick() {
        return 1.0 / multiplier;
    }

    /** {@return how many times faster than normal this speed is} */
    public double getMultiplier() {
        return multiplier;
    }

    /** {@return the text shown on the speed button, for example 4x} */
    public String getLabel() {
        return label;
    }

    /**
      * Finds the speed that matches a multiplier
      *
     * @param multiplier a saved multiplier
     * @return the matching speed, or 1x if none matches
     */
    public static ClockSpeed fromMultiplier(double multiplier) {
        for (ClockSpeed speed : values()) {
            if (Math.abs(speed.multiplier - multiplier) < 0.001) {
                return speed;
            }
        }
        return NORMAL;
    }

    @Override
    public String toString() {
        return label;
    }
}
