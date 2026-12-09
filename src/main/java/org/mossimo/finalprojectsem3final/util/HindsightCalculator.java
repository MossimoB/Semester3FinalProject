package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Market;
import org.mossimo.finalprojectsem3final.model.Stock;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HindsightCalculator {

    private HindsightCalculator() {
    }

    public static Map<String, Double> buyAndHoldReturns(Market market) {
        Map<String, Double> returns = new LinkedHashMap<>();
        for (Stock stock : market.getStocks()) {
            returns.put(stock.getSymbol(), stock.getTotalPercentChange());
        }
        return returns;
    }

    public static Stock bestStock(Market market) {
        return market.getStocks().stream()
                .max(Comparator.comparingDouble(Stock::getTotalPercentChange))
                .orElse(null);
    }
}
