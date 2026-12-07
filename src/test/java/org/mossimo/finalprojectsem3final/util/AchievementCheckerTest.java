package org.mossimo.finalprojectsem3final.util;

import org.mossimo.finalprojectsem3final.model.Achievement;
import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.Transaction;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AchievementCheckerTest {

    private Game game() {
        return Game.seededNoEvents(Difficulty.NORMAL, 84L);
    }

    private void playToEnd(Simulation simulation) {
        simulation.start();
        int guard = 0;

        while (!simulation.isFinished() && guard++ < 1000) {
            simulation.tick();
        }
    }

    @Test
    @DisplayName("Peak concurrent holdings is replayed from the trade history")
    void peakConcurrentHoldings_isReplayedCorrectly() {
        List<Transaction> history = new ArrayList<>();

        history.add(buy("NVT", 10, 1, 9));
        history.add(buy("GRG", 10, 1, 10));
        history.add(buy("MDC", 10, 1, 11));
        history.add(buy("AER", 10, 1, 12));
        history.add(sell("NVT", 10, 2, 9));
        history.add(sell("GRG", 10, 2, 10));

        assertEquals(4, AchievementChecker.peakConcurrentHoldings(history),
                "the peak is what matters, not what is held at the end");

        List<Transaction> partial = List.of(
                buy("NVT", 10, 1, 9),
                sell("NVT", 4, 1, 10));

        assertEquals(1, AchievementChecker.peakConcurrentHoldings(partial),
                "selling 4 of 10 still leaves the position open");

        List<Transaction> closed = List.of(
                buy("NVT", 10, 1, 9),
                sell("NVT", 10, 1, 10),
                buy("GRG", 5, 2, 9));

        assertEquals(1, AchievementChecker.peakConcurrentHoldings(closed),
                "never more than one company at a time here");

        assertEquals(0, AchievementChecker.peakConcurrentHoldings(List.of()),
                "a player who never traded held nothing");
    }

    @Test
    @DisplayName("Doing nothing earns nothing")
    void doingNothing_earnsNothing() {
        Game game = game();
        playToEnd(game.getSimulation());

        Set<Achievement> earned = AchievementChecker.check(game);

        assertFalse(earned.contains(Achievement.TARGET_REACHED));
        assertFalse(earned.contains(Achievement.DIVERSIFIED));
        assertFalse(earned.contains(Achievement.ACTIVE_TRADER));
        assertFalse(earned.contains(Achievement.ALL_IN));

        assertFalse(earned.contains(Achievement.BEAT_THE_MARKET),
                "sitting in cash cannot beat a rising market");
    }

    @Test
    @DisplayName("Holding four companies earns Diversified")
    void fourCompanies_earnsDiversified() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        simulation.start();

        for (String symbol : List.of("NVT", "GRG", "MDC", "FRB")) {
            portfolio.buy(game.getMarket().findBySymbol(symbol).orElseThrow(),
                    5, 1, 9);
        }

        playToEnd(simulation);

        Set<Achievement> earned = AchievementChecker.check(game);

        assertTrue(earned.contains(Achievement.DIVERSIFIED),
                "four companies at once should earn it");

        assertFalse(earned.contains(Achievement.ALL_IN),
                "a spread portfolio is the opposite of all in");
    }

    @Test
    @DisplayName("Putting everything into one company earns All In")
    void everythingInOne_earnsAllIn() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        simulation.start();

        Stock target = game.getMarket().findBySymbol("MDC").orElseThrow();

        portfolio.buy(target, portfolio.getMaxAffordable(target), 1, 9);

        playToEnd(simulation);

        Set<Achievement> earned = AchievementChecker.check(game);

        assertTrue(earned.contains(Achievement.ALL_IN),
                "spending everything on one company should earn it");

        assertFalse(earned.contains(Achievement.DIVERSIFIED));
    }

    @Test
    @DisplayName("Twenty trades earns Active Trader, and Patient requires winning")
    void tradeCounts_earnTheRightAchievements() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        simulation.start();

        Stock stock = game.getMarket().findBySymbol("MDC").orElseThrow();

        for (int i = 0; i < 12; i++) {
            portfolio.buy(stock, 1, 1, 9);
            portfolio.sell(stock, 1, 1, 10);
            simulation.tick();
        }

        playToEnd(simulation);

        Set<Achievement> earned = AchievementChecker.check(game);

        assertEquals(24, portfolio.getTradeCount());
        assertTrue(earned.contains(Achievement.ACTIVE_TRADER));

        assertFalse(earned.contains(Achievement.PATIENT),
                "Patient needs five trades or fewer");
    }

    @Test
    @DisplayName("Selling at a loss into a recovery earns Paper Hands")
    void sellingIntoARecovery_earnsPaperHands() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        Stock stock = game.getMarket().findBySymbol("NVT").orElseThrow();

        simulation.start();
        portfolio.buy(stock, 10, 1, 9);

        stock.setPrice(stock.getCurrentPrice() * 0.5);

        double soldAt = stock.getCurrentPrice();

        portfolio.sell(stock, 10, 2, 9);

        stock.setPrice(soldAt * 2);

        playToEnd(simulation);

        Set<Achievement> earned = AchievementChecker.check(game);

        assertTrue(earned.contains(Achievement.PAPER_HANDS),
                "sold at " + soldAt + ", it finished at " + stock.getCurrentPrice());

        assertTrue(Achievement.PAPER_HANDS.isUnflattering(),
                "this one is a lesson, not a prize");
    }

    private Transaction buy(String symbol, int shares, int day, int hour) {
        return new Transaction(Transaction.Type.BUY, symbol, symbol,
                shares, 100.0, day, hour, 0);
    }

    private Transaction sell(String symbol, int shares, int day, int hour) {
        return new Transaction(Transaction.Type.SELL, symbol, symbol,
                shares, 100.0, day, hour, 0);
    }
}
