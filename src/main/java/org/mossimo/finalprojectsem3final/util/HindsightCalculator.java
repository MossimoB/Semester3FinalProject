package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Works out what the player would have made by buying each company at the start
 * and holding it to the end
 */
public final class HindsightCalculator {

    private HindsightCalculator() {
    }

    /**
     * The percentage change of every company from its starting price to its
     * current price
     *
     * @param market the market at the end of the game
     * @return each company's symbol mapped to its percentage change, in board order
     */
    public static Map<String, Double> buyAndHoldReturns(Market market) {
        Map<String, Double> returns = new LinkedHashMap<>();
        for (Stock stock : market.getStocks()) {
            returns.put(stock.getSymbol(), stock.getTotalPercentChange());
        }
        return returns;
    }

    /**
     * Finds the company that went up the most over the game
     *
     * @param market the market at the end of the game
     * @return the best company, or null if the market is empty
     */
    public static Stock bestStock(Market market) {
        return market.getStocks().stream()
                .max(Comparator.comparingDouble(Stock::getTotalPercentChange))
                .orElse(null);
    }
}
