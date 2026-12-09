package org.mossimo.finalprojectsem3final.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Holds the player's pending orders and fills them when their price is reached
 *
 * <p>A stop-loss sells shares and a limit buy buys shares. Both fill on the first
 * hour that the company's price is at or below the order's trigger price. A filled
 * order is removed from the book
 */
public class OrderBook {

    private final List<PendingOrder> orders = new ArrayList<>();

    /**
     * Adds an order to the book
     *
     * @param order the order to wait for
     */
    public void add(PendingOrder order) {
        orders.add(order);
    }

    /**
     * Removes an order before it fills
     *
     * @param order the order to cancel
     * @return true if the order was in the book
     */
    public boolean cancel(PendingOrder order) {
        return orders.remove(order);
    }

    /**
     * Removes every pending order
     */
    public void clear() {
        orders.clear();
    }

    /** {@return the pending orders, as a list that cannot be changed} */
    public List<PendingOrder> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    /** {@return how many orders are still waiting} */
    public int size() {
        return orders.size();
    }

    /**
     * Checks every order against the current prices and fills the ones that are due
     *
     * <p>Called once per simulated hour. An order for a company that no longer
     * exists is dropped
     *
     * @param market    the market with the current prices
     * @param portfolio the account that buys or sells
     * @param day       the simulated day, recorded on the trade
     * @param hour      the simulated hour, recorded on the trade
     * @return the result of every order that filled this hour, which may be empty
     */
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
