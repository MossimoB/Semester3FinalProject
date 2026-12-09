package org.mossimo.finalprojectsem3final.model;

import org.mossimo.finalprojectsem3final.util.EventGenerator;

import java.util.ArrayList;
import java.util.List;

/**
 * The game clock and rules: advances the market one simulated hour at a time
 * and decides when the game is over
 *
 * <p>A day runs from the open hour to the close hour inclusive, so the default
 * 09:00 to 16:00 gives eight ticks per day and eighty per ten-day game
 */
public class Simulation {

    private final Market market;
    private final Portfolio portfolio;
    private final GameConfig config;

    private SimulationState state = SimulationState.NOT_STARTED;

    private int currentDay = 1;
    private int currentHour;

    private final List<Double> dailyValueHistory = new ArrayList<>();

    private double peakValue;

    private EventGenerator eventGenerator;

    private NewsEvent lastEvent;

    private final OrderBook orderBook = new OrderBook();

    /**
      * Creates a simulation at the opening hour of day 1, not yet started
      *
     * @param market    the companies being traded
     * @param portfolio the player's account
     * @param config    length of the game, trading hours and target
     */
    public Simulation(Market market, Portfolio portfolio, GameConfig config) {
        this.market = market;
        this.portfolio = portfolio;
        this.config = config;
        this.currentHour = config.getMarketOpenHour();
        this.peakValue = portfolio.getTotalValue();
    }

    /** Starts or resumes time if the current state allows it */
    public void start() {
        if (state.canStart()) {
            state = SimulationState.RUNNING;
        }
    }

    /** Stops time. The player can still trade at the frozen prices */
    public void pause() {
        if (state.canPause()) {
            state = SimulationState.PAUSED;
        }
    }

    /** Same as {@link #start()}, kept for readability at call sites */
    public void resume() {
        start();
    }

    /** Pauses a running game or starts a paused one */
    public void togglePause() {
        if (state.isTicking()) {
            pause();
        } else {
            start();
        }
    }

    /**
     * Advances one simulated hour: moves every price, rolls for a news event and
     * moves the clock, rolling over to the next day after the close
     *
     * @return true if time moved, false if the game is paused or finished
     */
    public boolean tick() {
        if (!state.isTicking()) {
            return false;
        }

        lastEvent = null;

        market.tick();

        orderBook.process(market, portfolio, currentDay, currentHour);

        if (eventGenerator != null) {
            lastEvent = eventGenerator.maybeGenerate(market, currentDay, currentHour);
        }

        currentHour++;

        if (currentHour > config.getMarketCloseHour()) {
            recordDailyClose();
            currentDay++;
            currentHour = config.getMarketOpenHour();
        }

        if (currentDay > config.getTotalDays()) {
            currentDay = config.getTotalDays();
            currentHour = config.getMarketCloseHour();
            state = SimulationState.FINISHED;
        }

        return true;
    }

    private void recordDailyClose() {
        double value = portfolio.getTotalValue();
        dailyValueHistory.add(value);
        if (value > peakValue) {
            peakValue = value;
        }
    }

    /** {@return true once the last hour of the last day has passed} */
    public boolean isFinished() {
        return state.isOver();
    }

    /** {@return true if the account's total value has reached the target} */
    public boolean hasWon() {
        return portfolio.getTotalValue() >= config.getTargetValue();
    }

    /** {@return true if the player's return is higher than the market index return} */
    public boolean beatTheMarket() {
        return portfolio.getReturnPercent() > market.getMarketIndex();
    }

    /** {@return how many simulated hours have passed since the game began} */
    public int getTicksElapsed() {
        int hoursPerDay = config.getHoursPerDay();
        return (currentDay - 1) * hoursPerDay + (currentHour - config.getMarketOpenHour());
    }

    /** {@return how far through the game we are, from 0.0 to 1.0} */
    public double getProgress() {
        if (isFinished() || config.getTotalTicks() == 0) {
            return 1.0;
        }
        return Math.min(1.0, (double) getTicksElapsed() / config.getTotalTicks());
    }

    /** {@return simulated hours left before the game ends} */
    public int getTicksRemaining() {
        if (isFinished()) {
            return 0;
        }
        return Math.max(0, config.getTotalTicks() - getTicksElapsed());
    }

    /** {@return dollars still needed to reach the target, never negative} */
    public double getAmountToTarget() {
        return Math.max(0, config.getTargetValue() - portfolio.getTotalValue());
    }

    /** {@return the clock as shown in the header, for example {@code Day 4 / 10   11:00}} */
    public String getClockLabel() {
        return String.format("Day %d / %d   %02d:00",
                currentDay, config.getTotalDays(), currentHour);
    }

    /** {@return the state's display name, for example Running or Paused} */
    public String getStateLabel() {
        return state.getDisplayName();
    }

    /**
     * Attaches the source of news events
     *
     * @param eventGenerator source of news events, or null to run without news
     */
    public void setEventGenerator(EventGenerator eventGenerator) {
        this.eventGenerator = eventGenerator;
    }

    /** {@return the news event source, or null if none is attached} */
    public EventGenerator getEventGenerator() {
        return eventGenerator;
    }

    public OrderBook getOrderBook() {
        return orderBook;
    }

    /** {@return the news event created by the most recent tick, or null if there was none} */
    public NewsEvent getLastEvent() {
        return lastEvent;
    }

    /** {@return the companies being traded} */
    public Market getMarket() {
        return market;
    }

    /** {@return the player's account} */
    public Portfolio getPortfolio() {
        return portfolio;
    }

    /** {@return the settings this game was built with} */
    public GameConfig getConfig() {
        return config;
    }

    /** {@return where the game is in its life cycle} */
    public SimulationState getState() {
        return state;
    }

    /** {@return the current day, starting at 1} */
    public int getCurrentDay() {
        return currentDay;
    }

    /** {@return the current hour on a 24-hour clock} */
    public int getCurrentHour() {
        return currentHour;
    }

    /** {@return the total value the player is aiming for} */
    public double getTargetValue() {
        return config.getTargetValue();
    }

    /** {@return the account's total value at each daily close, as a read-only copy} */
    public List<Double> getDailyValueHistory() {
        return List.copyOf(dailyValueHistory);
    }

    /** {@return the highest daily closing value the account has reached} */
    public double getPeakValue() {
        return peakValue;
    }

    /**
     * Puts the clock back to a saved position, used when loading a game
     *
     * @param day   the saved day
     * @param hour  the saved hour
     * @param state the saved state
     */
    public void restoreClock(int day, int hour, SimulationState state) {
        this.currentDay = day;
        this.currentHour = hour;
        this.state = state;
    }

    @Override
    public String toString() {
        return String.format("%s  %s  $%,.2f / $%,.2f",
                getClockLabel(), state, portfolio.getTotalValue(), config.getTargetValue());
    }
}
