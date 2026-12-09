package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.Holding;

/**
 * A read-only snapshot of one position, shaped for the portfolio table
 */
public class HoldingRow {

    private final String symbol;
    private final String companyName;
    private final int shares;
    private final double averageCost;
    private final double currentPrice;
    private final double currentValue;
    private final double costBasis;
    private final double profitLoss;
    private final double returnPercent;
    private final double breakEvenMovePercent;

    /**
     * What fraction of the whole account this position represents, 0 to 100
     */
    private final double weightPercent;

    /**
      * Takes a snapshot of one position for the portfolio table
      *
     * @param holding             the position to snapshot
     * @param portfolioTotalValue the account's total value, used for the weight column
     */
    public HoldingRow(Holding holding, double portfolioTotalValue) {
        this.symbol = holding.getSymbol();
        this.companyName = holding.getStock().getCompanyName();
        this.shares = holding.getShares();
        this.averageCost = holding.getAverageCost();
        this.currentPrice = holding.getStock().getCurrentPrice();
        this.currentValue = holding.getCurrentValue();
        this.costBasis = holding.getCostBasis();
        this.profitLoss = holding.getProfitLoss();
        this.returnPercent = holding.getReturnPercent();
        this.breakEvenMovePercent = holding.getBreakEvenMovePercent();

        this.weightPercent = (portfolioTotalValue == 0)
                ? 0
                : currentValue / portfolioTotalValue * 100.0;
    }

    /** {@return the company's ticker} */
    public String getSymbol() {
        return symbol;
    }

    /** {@return the full company name} */
    public String getCompanyName() {
        return companyName;
    }

    /** {@return shares held} */
    public int getShares() {
        return shares;
    }

    /** {@return the average price paid per share} */
    public double getAverageCost() {
        return averageCost;
    }

    /** {@return the latest price} */
    public double getCurrentPrice() {
        return currentPrice;
    }

    /** {@return what the position is worth now} */
    public double getCurrentValue() {
        return currentValue;
    }

    /** {@return what the position cost in total} */
    public double getCostBasis() {
        return costBasis;
    }

    /** {@return current value minus cost} */
    public double getProfitLoss() {
        return profitLoss;
    }

    /** {@return profit or loss as a percentage of cost} */
    public double getReturnPercent() {
        return returnPercent;
    }

    /** {@return how far the price must move to get back to break-even, in percent} */
    public double getBreakEvenMovePercent() {
        return breakEvenMovePercent;
    }

    /** {@return this position's share of the whole account, in percent} */
    public double getWeightPercent() {
        return weightPercent;
    }
}