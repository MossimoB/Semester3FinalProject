package org.mossimo.finalprojectsem3final.model;

import org.mossimo.finalprojectsem3final.util.EventGenerator;
import org.mossimo.finalprojectsem3final.util.PriceGenerator;

/**
 * One complete game: the settings, the random source, the market, the
 * player's portfolio and the simulation that drives them
 *
 * <p>Built only through the static factory methods so the pieces are always wired
 * together the same way
 */
public class Game {

    private final GameConfig config;
    private final PriceGenerator priceGenerator;
    private final Market market;
    private final Portfolio portfolio;
    private final Simulation simulation;

    private final EventGenerator eventGenerator;

    private Game(GameConfig config, PriceGenerator priceGenerator, Market market,
                 Portfolio portfolio, Simulation simulation, EventGenerator eventGenerator) {
        this.config = config;
        this.priceGenerator = priceGenerator;
        this.market = market;
        this.portfolio = portfolio;
        this.simulation = simulation;
        this.eventGenerator = eventGenerator;
    }

    /**
     * Builds every part of a game from a configuration
     *
     * @param config difficulty, seed and event settings
     * @return a game that has not started yet
     */
    public static Game create(GameConfig config) {
        PriceGenerator generator = new PriceGenerator(config.getSeed());

        Market market = Market.createDefaultMarket(generator, config.getVolatilityMultiplier());
        Portfolio portfolio = new Portfolio(config.getStartingCash());
        Simulation simulation = new Simulation(market, portfolio, config);

        EventGenerator eventGenerator = new EventGenerator(generator);
        eventGenerator.setEnabled(config.isEventsEnabled());
        simulation.setEventGenerator(eventGenerator);

        return new Game(config, generator, market, portfolio, simulation, eventGenerator);
    }

    /**
      * Starts a fresh game
      *
     * @param difficulty the chosen difficulty
     * @return a new game with a random seed and news events on
     */
    public static Game newGame(Difficulty difficulty) {
        return create(GameConfig.standard(difficulty));
    }

    /**
      * Starts a fresh game with news events on or off
      *
     * @param difficulty    the chosen difficulty
     * @param eventsEnabled whether news events can happen
     * @return a new game with a random seed
     */
    public static Game newGame(Difficulty difficulty, boolean eventsEnabled) {
        return create(GameConfig.standard(difficulty, eventsEnabled));
    }

    /**
      * Builds a game from a fixed seed
      *
     * @param difficulty the chosen difficulty
     * @param seed       the random seed, so the same market can be replayed
     * @return a game whose prices are fully determined by the seed
     */
    public static Game seeded(Difficulty difficulty, long seed) {
        return create(GameConfig.seeded(difficulty, seed));
    }

    /**
      * Builds a game from a fixed seed with news events on or off
      *
     * @param difficulty    the chosen difficulty
     * @param seed          the random seed
     * @param eventsEnabled whether news events can happen
     * @return a reproducible game
     */
    public static Game seeded(Difficulty difficulty, long seed, boolean eventsEnabled) {
        return create(GameConfig.seeded(difficulty, seed, eventsEnabled));
    }

    /**
     * Used by tests that need prices without news shocks
     *
     * @param difficulty the chosen difficulty
     * @param seed       the random seed
     * @return a reproducible game with news turned off
     */
    public static Game seededNoEvents(Difficulty difficulty, long seed) {
        return create(GameConfig.seeded(difficulty, seed, false));
    }

    /** {@return a brand new game with the same difficulty and event setting but a new seed} */
    public Game restart() {
        return newGame(config.getDifficulty(), config.isEventsEnabled());
    }

    /** {@return the settings this game was built with} */
    public GameConfig getConfig() {
        return config;
    }

    /** {@return the seeded random source shared by prices and events} */
    public PriceGenerator getPriceGenerator() {
        return priceGenerator;
    }

    /** {@return the news event source} */
    public EventGenerator getEventGenerator() {
        return eventGenerator;
    }

    /** {@return the six companies} */
    public Market getMarket() {
        return market;
    }

    /** {@return the player's account} */
    public Portfolio getPortfolio() {
        return portfolio;
    }

    /** {@return the clock and rules} */
    public Simulation getSimulation() {
        return simulation;
    }

    @Override
    public String toString() {
        return "Game[" + config + "] " + simulation;
    }
}
