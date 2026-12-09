package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.EventType;
import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.NewsEvent;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.ArrayList;
import java.util.List;

/**
 * Rolls for random news once per simulated hour
 *
 * <p>There is a 6% chance of news each hour. When news happens, one time in five
 * it hits the whole market and otherwise it hits one random company. It shares
 * the price generator's random source, so a seeded game replays the same news
 */
public class EventGenerator {
    private static final double EVENT_CHANCE_PER_TICK = 0.06;

    private static final double MARKET_WIDE_SHARE = 0.20;

    private final PriceGenerator priceGenerator;

    private final List<NewsEvent> history = new ArrayList<>();

    private boolean enabled = true;

    /**
     * Creates a generator with news turned on
     *
     * @param priceGenerator the seeded random source, also used to apply the price shock
     */
    public EventGenerator(PriceGenerator priceGenerator) {
        this.priceGenerator = priceGenerator;
    }

    /**
     * Rolls for news and, if it happens, applies the price shock
     *
     * @param market the companies that can be affected
     * @param day    the current day, recorded on the event
     * @param hour   the current hour, recorded on the event
     * @return the event that happened, or null if there was no news this hour
     */
    public NewsEvent maybeGenerate(Market market, int day, int hour) {
        if (!enabled || market.size() == 0) {
            return null;
        }

        if (!priceGenerator.rollChance(EVENT_CHANCE_PER_TICK)) {
            return null;
        }

        NewsEvent event = priceGenerator.rollChance(MARKET_WIDE_SHARE)
                ? generateMarketWide(market, day, hour)
                : generateSingleCompany(market, day, hour);

        history.add(event);
        return event;
    }

    private NewsEvent generateSingleCompany(Market market, int day, int hour) {
        EventType[] types = EventType.singleCompanyTypes();
        EventType type = types[priceGenerator.getRandom().nextInt(types.length)];

        Stock stock = priceGenerator.pickRandom(market.getStocks());

        double percent = priceGenerator.randomBetween(type.getMinPercent(), type.getMaxPercent());

        priceGenerator.applyShock(stock, percent);

        return NewsEvent.forCompany(type, stock, percent, day, hour);
    }

    private NewsEvent generateMarketWide(Market market, int day, int hour) {
        EventType[] types = EventType.marketWideTypes();
        EventType type = types[priceGenerator.getRandom().nextInt(types.length)];

        double percent = priceGenerator.randomBetween(type.getMinPercent(), type.getMaxPercent());

        for (Stock stock : market.getStocks()) {
            priceGenerator.applyShock(stock, percent);
        }

        return NewsEvent.forMarket(type, percent, day, hour);
    }

    /** {@return every event so far, oldest first, as a read-only copy} */
    public List<NewsEvent> getHistory() {
        return List.copyOf(history);
    }

    /** {@return the most recent event, or null if none has happened} */
    public NewsEvent getLatest() {
        return history.isEmpty() ? null : history.get(history.size() - 1);
    }

    /** {@return how many events have happened} */
    public int getEventCount() {
        return history.size();
    }

    /** {@return true if news can happen} */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Turns news on or off
     *
     * @param enabled false to turn news off, used by tests and the settings screen
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** {@return the probability of news in any one hour} */
    public static double getEventChancePerTick() {
        return EVENT_CHANCE_PER_TICK;
    }
}
