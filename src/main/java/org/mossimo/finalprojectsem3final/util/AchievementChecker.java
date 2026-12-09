package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Achievement;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Holding;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.Transaction;

import java.util.EnumSet;
import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Works out which achievements a finished game earned by looking at the
 * final portfolio, the trade history and the price history
 */
public class AchievementChecker {

    private static final int ACTIVE_TRADER_TRADES = 20;
    private static final int PATIENT_TRADES = 5;

    private static final int DIVERSIFIED_COMPANIES = 4;
    private static final double ALL_IN_PERCENT = 90.0;
    private static final double DIP_PERCENT = -20.0;
    private static final double DIAMOND_HANDS_DROP = 25.0;
    private static final double PERFECT_EXIT_TOLERANCE = 5.0;
    private static final double CRASH_DRAWDOWN = 20.0;

    private AchievementChecker() {
    }

    /**
      * Checks every achievement against a finished game
      *
     * @param game a finished game
     * @return every achievement earned, in declaration order
     */
    public static Set<Achievement> check(Game game) {
        Set<Achievement> earned = EnumSet.noneOf(Achievement.class);

        Portfolio portfolio = game.getPortfolio();
        List<Transaction> transactions = portfolio.getTransactions();

        // Outcome

        if (game.getSimulation().hasWon()) {
            earned.add(Achievement.TARGET_REACHED);
        }

        if (game.getSimulation().beatTheMarket()) {
            earned.add(Achievement.BEAT_THE_MARKET);
        }

        if (portfolio.getTotalValue() >= portfolio.getStartingCash() * 2) {
            earned.add(Achievement.DOUBLED_UP);
        }

        // Behaviour

        if (portfolio.getTradeCount() >= ACTIVE_TRADER_TRADES) {
            earned.add(Achievement.ACTIVE_TRADER);
        }

        if (game.getSimulation().hasWon()
                && portfolio.getTradeCount() <= PATIENT_TRADES) {
            earned.add(Achievement.PATIENT);
        }

        // Strategy

        if (peakConcurrentHoldings(transactions) >= DIVERSIFIED_COMPANIES) {
            earned.add(Achievement.DIVERSIFIED);
        }

        if (maxSinglePositionPercent(game) >= ALL_IN_PERCENT) {
            earned.add(Achievement.ALL_IN);
        }

        if (boughtADip(game, transactions)) {
            earned.add(Achievement.BOUGHT_THE_DIP);
        }

        if (heldThroughADrop(game)) {
            earned.add(Achievement.DIAMOND_HANDS);
        }

        if (soldNearThePeak(game, transactions)) {
            earned.add(Achievement.PERFECT_EXIT);
        }

        // Painful

        double accountDrawdown = StatisticsCalculator.maxDrawdownPercent(
                game.getSimulation().getDailyValueHistory());

        if (accountDrawdown >= CRASH_DRAWDOWN && portfolio.getProfitLoss() > 0) {
            earned.add(Achievement.SURVIVED_THE_CRASH);
        }

        if (soldTooEarly(game, transactions)) {
            earned.add(Achievement.PAPER_HANDS);
        }

        return earned;
    }

    /**
     * Replays the trades in order and tracks how many different companies were
     * held at once
     *
     * @param transactions every trade, oldest first
     * @return the largest number of companies held at the same time
     */
    static int peakConcurrentHoldings(List<Transaction> transactions) {
        Map<String, Integer> shares = new HashMap<>();
        int peak = 0;

        for (Transaction transaction : transactions) {
            int change = transaction.isBuy()
                    ? transaction.getShares()
                    : -transaction.getShares();

            shares.merge(transaction.getSymbol(), change, Integer::sum);

            int held = (int) shares.values().stream()
                    .filter(count -> count > 0).count();

            peak = Math.max(peak, held);
        }

        return peak;
    }

    private static double maxSinglePositionPercent(Game game) {
        double total = game.getPortfolio().getTotalValue();

        if (total <= 0) {
            return 0;
        }

        double biggest = 0;

        for (Holding holding : game.getPortfolio().getHoldings()) {
            biggest = Math.max(biggest,
                    holding.getCurrentValue() / total * 100.0);
        }

        return biggest;
    }

    private static boolean boughtADip(Game game, List<Transaction> transactions) {
        for (Transaction transaction : transactions) {
            if (!transaction.isBuy()) {
                continue;
            }

            Stock stock = game.getMarket()
                    .findBySymbol(transaction.getSymbol()).orElse(null);

            if (stock == null) {
                continue;
            }

            double percentFromStart =
                    (transaction.getPricePerShare() - stock.getStartingPrice())
                            / stock.getStartingPrice() * 100.0;

            if (percentFromStart <= DIP_PERCENT) {
                return true;
            }
        }

        return false;
    }

    private static boolean heldThroughADrop(Game game) {
        for (Holding holding : game.getPortfolio().getHoldings()) {
            List<Double> history = holding.getStock().getPriceHistory();

            double low = StatisticsCalculator.min(history);
            double averageCost = holding.getAverageCost();

            if (averageCost <= 0) {
                continue;
            }

            double worstDrop = (averageCost - low) / averageCost * 100.0;

            if (worstDrop >= DIAMOND_HANDS_DROP && holding.getProfitLoss() > 0) {
                return true;
            }
        }

        return false;
    }

    private static boolean soldNearThePeak(Game game, List<Transaction> transactions) {
        for (Transaction transaction : transactions) {
            if (transaction.isBuy()) {
                continue;
            }

            Stock stock = game.getMarket()
                    .findBySymbol(transaction.getSymbol()).orElse(null);

            if (stock == null) {
                continue;
            }

            double high = StatisticsCalculator.max(stock.getPriceHistory());

            if (high <= 0) {
                continue;
            }

            double belowPeak =
                    (high - transaction.getPricePerShare()) / high * 100.0;

            if (belowPeak <= PERFECT_EXIT_TOLERANCE) {
                return true;
            }
        }

        return false;
    }

    private static boolean soldTooEarly(Game game, List<Transaction> transactions) {
        for (Transaction transaction : transactions) {
            if (transaction.isBuy() || transaction.getRealisedProfit() >= 0) {
                continue;
            }

            Stock stock = game.getMarket()
                    .findBySymbol(transaction.getSymbol()).orElse(null);

            if (stock == null) {
                continue;
            }

            if (stock.getCurrentPrice() > transaction.getPricePerShare()) {
                return true;
            }
        }

        return false;
    }
}
