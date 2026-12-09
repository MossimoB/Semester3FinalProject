package org.mossimo.finalprojectsem3final.model;

/**
 * Everything that defines a game before it starts: difficulty, length,
 * trading hours, random seed and whether news events are on
 *
 * <p>Immutable, so it can be shared and saved safely
 */
public class GameConfig {

    /** The market opens at 09:00 */
    public static final int DEFAULT_MARKET_OPEN_HOUR = 9;

    /** The last trading hour is 16:00 */
    public static final int DEFAULT_MARKET_CLOSE_HOUR = 16;

    private final Difficulty difficulty;
    private final int totalDays;
    private final int marketOpenHour;
    private final int marketCloseHour;
    private final long seed;
    private final boolean eventsEnabled;

    /**
      * Creates a configuration from explicit values
      *
     * @param difficulty      starting cash, target and volatility
     * @param totalDays       how many days the game lasts
     * @param marketOpenHour  first hour of each day
     * @param marketCloseHour last hour of each day
     * @param seed            random seed for the price generator
     * @param eventsEnabled   whether news events can happen
     */
    public GameConfig(Difficulty difficulty, int totalDays,
                      int marketOpenHour, int marketCloseHour,
                      long seed, boolean eventsEnabled) {
        this.difficulty = difficulty;
        this.totalDays = totalDays;
        this.marketOpenHour = marketOpenHour;
        this.marketCloseHour = marketCloseHour;
        this.seed = seed;
        this.eventsEnabled = eventsEnabled;
    }

    /**
      * Standard configuration for a normal game
      *
     * @param difficulty the chosen difficulty
     * @return a configuration with a time-based seed and events on
     */
    public static GameConfig standard(Difficulty difficulty) {
        return standard(difficulty, true);
    }

    /**
      * Standard configuration with news events on or off
      *
     * @param difficulty    the chosen difficulty
     * @param eventsEnabled whether news events can happen
     * @return a configuration with a time-based seed
     */
    public static GameConfig standard(Difficulty difficulty, boolean eventsEnabled) {
        return new GameConfig(difficulty, difficulty.getTotalDays(),
                DEFAULT_MARKET_OPEN_HOUR, DEFAULT_MARKET_CLOSE_HOUR,
                System.nanoTime(), eventsEnabled);
    }

    /**
      * Configuration with a fixed seed
      *
     * @param difficulty the chosen difficulty
     * @param seed       a fixed seed
     * @return a reproducible configuration with events on
     */
    public static GameConfig seeded(Difficulty difficulty, long seed) {
        return seeded(difficulty, seed, true);
    }

    /**
      * Configuration with a fixed seed and news events on or off
      *
     * @param difficulty    the chosen difficulty
     * @param seed          a fixed seed
     * @param eventsEnabled whether news events can happen
     * @return a reproducible configuration
     */
    public static GameConfig seeded(Difficulty difficulty, long seed, boolean eventsEnabled) {
        return new GameConfig(difficulty, difficulty.getTotalDays(),
                DEFAULT_MARKET_OPEN_HOUR, DEFAULT_MARKET_CLOSE_HOUR,
                seed, eventsEnabled);
    }

    /** {@return trading hours per day, counting both the open and the close hour} */
    public int getHoursPerDay() {
        return marketCloseHour - marketOpenHour + 1;
    }

    /** {@return simulated hours in the whole game} */
    public int getTotalTicks() {
        return totalDays * getHoursPerDay();
    }

    /** {@return the cash the player starts with} */
    public double getStartingCash() {
        return difficulty.getStartingCash();
    }

    /** {@return the total value needed to win} */
    public double getTargetValue() {
        return difficulty.getTargetValue();
    }

    /** {@return how much wilder or calmer than normal the market is} */
    public double getVolatilityMultiplier() {
        return difficulty.getVolatilityMultiplier();
    }

    /** {@return the chosen difficulty} */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /** {@return how many days the game lasts} */
    public int getTotalDays() {
        return totalDays;
    }

    /** {@return the first hour of each trading day} */
    public int getMarketOpenHour() {
        return marketOpenHour;
    }

    /** {@return the last hour of each trading day} */
    public int getMarketCloseHour() {
        return marketCloseHour;
    }

    /** {@return the random seed, which is what a save file stores to rebuild the market} */
    public long getSeed() {
        return seed;
    }

    /** {@return true if news events can happen} */
    public boolean isEventsEnabled() {
        return eventsEnabled;
    }

    @Override
    public String toString() {
        return String.format("%s, %d days, $%,.0f to $%,.0f, seed %d",
                difficulty.getDisplayName(), totalDays,
                getStartingCash(), getTargetValue(), seed);
    }
}
