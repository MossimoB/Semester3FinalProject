package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.EventType;
import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.NewsEvent;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.ArrayList;
import java.util.List;

public class EventGenerator {
    private static final double EVENT_CHANCE_PER_TICK = 0.06;

    private static final double MARKET_WIDE_SHARE = 0.20;

    private final PriceGenerator priceGenerator;

    private final List<NewsEvent> history = new ArrayList<>();

    private boolean enabled = true;

    public EventGenerator(PriceGenerator priceGenerator) {
        this.priceGenerator = priceGenerator;
    }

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

    public List<NewsEvent> getHistory() {
        return List.copyOf(history);
    }

    public NewsEvent getLatest() {
        return history.isEmpty() ? null : history.get(history.size() - 1);
    }

    public int getEventCount() {
        return history.size();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public static double getEventChancePerTick() {
        return EVENT_CHANCE_PER_TICK;
    }
}
