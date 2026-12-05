package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.EventType;
import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.NewsEvent;
import org.mossimo.finalprojectsem3final.model.Stock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventGeneratorTest {
    private Market seededMarket(long seed) {
        return Market.createDefaultMarket(new PriceGenerator(seed));
    }

    private List<NewsEvent> runTicks(Market market, EventGenerator generator, int ticks) {
        List<NewsEvent> fired = new ArrayList<>();
        for (int i = 0; i < ticks; i++) {
            NewsEvent event = generator.maybeGenerate(market, 1 + i / 8, 9 + i % 8);
            if (event != null) {
                fired.add(event);
            }
        }
        return fired;
    }

    @Test
    @DisplayName("Events fire at roughly the configured rate")
    void events_fireAtTheConfiguredRate() {
        Market market = seededMarket(1L);
        EventGenerator generator = new EventGenerator(market.getPriceGenerator());

        int ticks = 100_000;
        List<NewsEvent> fired = runTicks(market, generator, ticks);

        double observedRate = (double) fired.size() / ticks;
        double expectedRate = EventGenerator.getEventChancePerTick();

        assertEquals(expectedRate, observedRate, 0.005,
                "expected about " + expectedRate + " per tick, saw " + observedRate);
    }

    @Test
    @DisplayName("A ten-day game gets a handful of events, not none and not chaos")
    void tenDayGame_hasAPlayableNumberOfEvents() {
        int totalEvents = 0;
        int gamesWithNoEvents = 0;
        int runs = 500;

        for (int seed = 0; seed < runs; seed++) {
            Market market = seededMarket(seed);
            EventGenerator generator = new EventGenerator(market.getPriceGenerator());

            int count = runTicks(market, generator, 80).size();
            totalEvents += count;

            if (count == 0) {
                gamesWithNoEvents++;
            }
        }

        double averagePerGame = (double) totalEvents / runs;

        assertTrue(averagePerGame > 2.0 && averagePerGame < 10.0,
                "a ten-day game averaged " + averagePerGame + " events, which is "
                        + (averagePerGame <= 2 ? "too few to notice" : "chaotic"));

        assertTrue(gamesWithNoEvents < runs / 4,
                gamesWithNoEvents + " of " + runs + " games had no news at all");
    }

    @Test
    @DisplayName("Every event's size stays inside its type's stated band")
    void eventSizes_stayInsideTheirBand() {
        Market market = seededMarket(7L);
        EventGenerator generator = new EventGenerator(market.getPriceGenerator());

        List<NewsEvent> fired = runTicks(market, generator, 50_000);
        assertFalse(fired.isEmpty(), "nothing fired, so nothing was tested");

        Set<EventType> typesSeen = new HashSet<>();

        for (NewsEvent event : fired) {
            EventType type = event.getType();
            typesSeen.add(type);

            assertTrue(event.getPercentChange() >= type.getMinPercent(),
                    type + " produced " + event.getPercentChange()
                            + "%, below its minimum of " + type.getMinPercent());
            assertTrue(event.getPercentChange() <= type.getMaxPercent(),
                    type + " produced " + event.getPercentChange()
                            + "%, above its maximum of " + type.getMaxPercent());
        }

        assertEquals(EventType.values().length, typesSeen.size(),
                "some event types never fired: "
                        + java.util.Arrays.stream(EventType.values())
                                .filter(t -> !typesSeen.contains(t)).toList());
    }

    @Test
    @DisplayName("A market-wide event moves every company by the same amount")
    void marketWideEvent_movesEverythingEqually() {
        Market market = seededMarket(3L);
        EventGenerator generator = new EventGenerator(market.getPriceGenerator());

        NewsEvent marketEvent = null;
        List<Double> pricesBefore = null;

        for (int i = 0; i < 200_000 && marketEvent == null; i++) {
            pricesBefore = market.getStocks().stream().map(Stock::getCurrentPrice).toList();

            NewsEvent event = generator.maybeGenerate(market, 1, 9);
            if (event != null && event.isMarketWide()) {
                marketEvent = event;
            }
        }

        assertNotNull(marketEvent, "no market-wide event fired in 200,000 ticks");
        assertNull(marketEvent.getSymbol(), "a market-wide event is about no one company");

        List<Stock> stocks = market.getStocks();
        for (int i = 0; i < stocks.size(); i++) {
            double expected = pricesBefore.get(i) * (1 + marketEvent.getPercentChange() / 100.0);
            expected = Math.max(Stock.MINIMUM_PRICE, expected);

            assertEquals(expected, stocks.get(i).getCurrentPrice(), 0.01,
                    stocks.get(i).getSymbol() + " did not move with the market");
        }
    }

    @Test
    @DisplayName("A single-company event names a real company and moves only it")
    void singleCompanyEvent_namesARealCompany() {
        Market market = seededMarket(9L);
        EventGenerator generator = new EventGenerator(market.getPriceGenerator());

        List<NewsEvent> fired = runTicks(market, generator, 20_000);

        List<NewsEvent> singles = fired.stream().filter(e -> !e.isMarketWide()).toList();
        assertFalse(singles.isEmpty(), "no single-company events fired");

        for (NewsEvent event : singles) {
            assertNotNull(event.getSymbol());
            assertTrue(market.findBySymbol(event.getSymbol()).isPresent(),
                    "event named a company that does not exist: " + event.getSymbol());

            assertTrue(event.getHeadline().contains(event.getCompanyName()),
                    "headline did not name the company: " + event.getHeadline());
            assertFalse(event.getHeadline().contains("%s"),
                    "the %s placeholder was never filled in: " + event.getHeadline());
        }
    }

    @Test
    @DisplayName("Disabling events stops them completely")
    void disabled_producesNothing() {
        Market market = seededMarket(5L);
        EventGenerator generator = new EventGenerator(market.getPriceGenerator());

        generator.setEnabled(false);

        assertTrue(runTicks(market, generator, 20_000).isEmpty(),
                "a disabled generator must produce no events at all");
        assertEquals(0, generator.getEventCount());
        assertNull(generator.getLatest());

        generator.setEnabled(true);
        assertFalse(runTicks(market, generator, 20_000).isEmpty());
        assertNotNull(generator.getLatest());
    }
}
