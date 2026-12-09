package org.mossimo.finalprojectsem3final.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class HindsightCalculatorTest {

    private static final double TOLERANCE = 0.001;

    private Market market;
    private Stock up;
    private Stock down;
    private Stock flat;

    @BeforeEach
    void setUp() {
        market = new Market(new PriceGenerator(1L));
        up = new Stock("UPP", "Up Co", "Technology", "Test.", 100.00, 0.05, 0.0);
        down = new Stock("DWN", "Down Co", "Energy", "Test.", 100.00, 0.05, 0.0);
        flat = new Stock("FLT", "Flat Co", "Retail", "Test.", 100.00, 0.05, 0.0);
        market.addStock(up);
        market.addStock(down);
        market.addStock(flat);
    }

    @Test
    @DisplayName("The best stock is the one with the highest total change")
    void bestStock_returnsHighest() {
        up.setPrice(150.00);
        down.setPrice(60.00);

        assertSame(up, HindsightCalculator.bestStock(market));
    }

    @Test
    @DisplayName("Buy and hold returns have one entry per stock in market order")
    void buyAndHoldReturns_followMarketOrder() {
        up.setPrice(150.00);
        down.setPrice(60.00);

        Map<String, Double> returns = HindsightCalculator.buyAndHoldReturns(market);

        assertEquals(3, returns.size());
        assertEquals(List.of("UPP", "DWN", "FLT"), new ArrayList<>(returns.keySet()));
        assertEquals(50.0, returns.get("UPP"), TOLERANCE);
        assertEquals(-40.0, returns.get("DWN"), TOLERANCE);
    }

    @Test
    @DisplayName("A stock that has not moved returns zero percent")
    void unmovedStock_returnsZero() {
        up.setPrice(150.00);

        assertEquals(0.0, HindsightCalculator.buyAndHoldReturns(market).get("FLT"), TOLERANCE);
    }

    @Test
    @DisplayName("An empty market has no best stock")
    void emptyMarket_hasNoBestStock() {
        assertNull(HindsightCalculator.bestStock(new Market(new PriceGenerator(1L))));
    }

    @Test
    @DisplayName("The default market gives six entries in market order")
    void defaultMarket_hasSixEntries() {
        Market defaults = Market.createDefaultMarket(new PriceGenerator(3L));

        List<String> expected = defaults.getStocks().stream().map(Stock::getSymbol).toList();

        assertEquals(6, HindsightCalculator.buyAndHoldReturns(defaults).size());
        assertEquals(expected, new ArrayList<>(HindsightCalculator.buyAndHoldReturns(defaults).keySet()));
    }
}
