package org.mossimo.finalprojectsem3final.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class OrderBook {

    private final List<PendingOrder> orders = new ArrayList<>();

    public void add(PendingOrder order) {
        orders.add(order);
    }

    public boolean cancel(PendingOrder order) {
        return orders.remove(order);
    }

    public void clear() {
        orders.clear();
    }

    public List<PendingOrder> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public int size() {
        return orders.size();
    }

    public List<TradeResult> process(Market market, Portfolio portfolio, int day, int hour) {
        List<TradeResult> results = new ArrayList<>();

        for (PendingOrder order : new ArrayList<>(orders)) {
            Optional<Stock> found = market.findBySymbol(order.getSymbol());
            if (found.isEmpty()) {
                orders.remove(order);
                continue;
            }

            Stock stock = found.get();
            if (stock.getCurrentPrice() > order.getTriggerPrice()) {
                continue;
            }

            orders.remove(order);
            if (order.getType() == PendingOrder.Type.STOP_LOSS) {
                results.add(portfolio.sell(stock, order.getQuantity(), day, hour));
            } else {
                results.add(portfolio.buy(stock, order.getQuantity(), day, hour));
            }
        }

        return results;
    }
}
