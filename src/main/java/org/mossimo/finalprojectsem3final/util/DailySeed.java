package org.mossimo.finalprojectsem3final.util;

import java.time.LocalDate;

/**
 * Turns a date into a seed for the daily challenge
 *
 * <p>Everyone who starts the daily challenge on the same day, at the same
 * difficulty, plays the same market
 */
public final class DailySeed {

    private DailySeed() {
    }

    /**
     * Builds the seed for a date by writing it as one number, for example
     * December 9 2026 becomes 20261209
     *
     * @param date the day of the challenge
     * @return the seed for that day
     */
    public static long forDate(LocalDate date) {
        return date.getYear() * 10000L + date.getMonthValue() * 100L + date.getDayOfMonth();
    }

    /** {@return the seed for today's daily challenge} */
    public static long today() {
        return forDate(LocalDate.now());
    }
}
