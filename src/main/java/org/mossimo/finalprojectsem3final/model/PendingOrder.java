package org.mossimo.finalprojectsem3final.model;

/**
 * An order that waits until a company's price falls to a chosen level
 *
 * <p>The {@link OrderBook} checks it every hour and fills it automatically
 */
public class PendingOrder {

    /** The two kinds of pending order */
    public enum Type {
        /** Sells shares when the price drops to the trigger, to limit a loss */
        STOP_LOSS("Stop-loss"),
        /** Buys shares when the price drops to the trigger, to buy cheaper */
        LIMIT_BUY("Limit buy");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        /** {@return the name shown to the player} */
        public String getLabel() {
            return label;
        }
    }

    private final String symbol;
    private final Type type;
    private final double triggerPrice;
    private final int quantity;

    /**
     * Creates an order
     *
     * @param symbol       the company's ticker symbol
     * @param type         stop-loss or limit buy
     * @param triggerPrice the price at or below which the order fills
     * @param quantity     how many shares to sell or buy
     */
    public PendingOrder(String symbol, Type type, double triggerPrice, int quantity) {
        this.symbol = symbol;
        this.type = type;
        this.triggerPrice = triggerPrice;
        this.quantity = quantity;
    }

    /** {@return the company's ticker symbol} */
    public String getSymbol() {
        return symbol;
    }

    /** {@return whether this is a stop-loss or a limit buy} */
    public Type getType() {
        return type;
    }

    /** {@return the price at or below which the order fills} */
    public double getTriggerPrice() {
        return triggerPrice;
    }

    /** {@return how many shares the order sells or buys} */
    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%s %d %s at $%,.2f", type.getLabel(), quantity, symbol, triggerPrice);
    }
}
