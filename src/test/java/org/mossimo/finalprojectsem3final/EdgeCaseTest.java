package org.mossimo.finalprojectsem3final;

import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.TradeResult;
import org.mossimo.finalprojectsem3final.util.Formatters;
import org.mossimo.finalprojectsem3final.util.PriceGenerator;
import org.mossimo.finalprojectsem3final.util.StatisticsCalculator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdgeCaseTest {
    private static final double TOLERANCE = 0.001;

    private Game game() {
        return Game.seededNoEvents(Difficulty.NORMAL, 84L);
    }

    @Test
    @DisplayName("Integer.MAX_VALUE shares does not overflow into a free purchase")
    void enormousQuantity_isRejectedNotOverflowed() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Stock stock = game.getMarket().findBySymbol("NVT").orElseThrow();

        TradeResult result = portfolio.buy(stock, Integer.MAX_VALUE, 1, 9);

        assertTrue(result.isRejected());
        assertEquals(TradeResult.Failure.INSUFFICIENT_FUNDS, result.getFailure());
        assertEquals(10_000.00, portfolio.getCash(), TOLERANCE, "no money moved");
        assertEquals(0, portfolio.getSharesOwned("NVT"));
    }

    @Test
    @DisplayName("A player with no money can still be shown the interface")
    void brokePlayer_doesNotBreakAnything() {
        Portfolio portfolio = new Portfolio(0.0);
        Game game = game();
        Stock stock = game.getMarket().findBySymbol("NVT").orElseThrow();

        assertEquals(0.0, portfolio.getTotalValue(), TOLERANCE);
        assertEquals(0.0, portfolio.getHoldingsValue(), TOLERANCE);
        assertEquals(0.0, portfolio.getInvestedPercent(), TOLERANCE);
        assertFalse(Double.isNaN(portfolio.getReturnPercent()),
                "0/0 must not produce NaN");

        assertEquals(0, portfolio.getMaxAffordable(stock));
        assertTrue(portfolio.buy(stock, 1, 1, 9).isRejected());
    }

    @Test
    @DisplayName("Buying and selling the same share repeatedly stays consistent")
    void rapidRoundTrips_stayConsistent() {
        Game game = game();
        Portfolio portfolio = game.getPortfolio();
        Stock stock = game.getMarket().findBySymbol("MDC").orElseThrow();

        double cashBefore = portfolio.getCash();

        for (int i = 0; i < 200; i++) {
            portfolio.buy(stock, 1, 1, 9);
            portfolio.sell(stock, 1, 1, 9);
        }

        assertEquals(cashBefore, portfolio.getCash(), 0.01,
                "400 trades at an unchanged price should be cash neutral");
        assertTrue(portfolio.getHoldings().isEmpty());
        assertEquals(400, portfolio.getTradeCount());
    }

    @Test
    @DisplayName("A very long simulation stays numerically sane")
    void longRun_staysSane() {
        Game game = Game.seededNoEvents(Difficulty.HARD, 3L);
        Simulation simulation = game.getSimulation();
        simulation.start();

        for (int i = 0; i < 5_000; i++) {
            game.getMarket().tick();
        }

        for (Stock stock : game.getMarket().getStocks()) {
            double price = stock.getCurrentPrice();

            assertTrue(price >= Stock.MINIMUM_PRICE,
                    stock.getSymbol() + " fell below the floor: " + price);
            assertFalse(Double.isNaN(price), stock.getSymbol() + " went NaN");
            assertFalse(Double.isInfinite(price), stock.getSymbol() + " went infinite");
            assertEquals(5_001, stock.getHistorySize(), "one entry per tick, plus the open");
        }
    }

    @Test
    @DisplayName("Statistics on empty and single-element lists return 0, not NaN")
    void statistics_handleEmptyInput() {
        List<Double> empty = List.of();
        List<Double> single = List.of(42.0);

        for (List<Double> input : List.of(empty, single)) {
            assertFalse(Double.isNaN(StatisticsCalculator.standardDeviation(input)));
            assertFalse(Double.isNaN(StatisticsCalculator.variance(input)));
            assertFalse(Double.isNaN(StatisticsCalculator.coefficientOfVariation(input)));
            assertFalse(Double.isNaN(StatisticsCalculator.maxDrawdownPercent(input)));
        }

        assertEquals(0.0, StatisticsCalculator.mean(empty), TOLERANCE);
        assertEquals(42.0, StatisticsCalculator.mean(single), TOLERANCE);
        assertEquals(0.0, StatisticsCalculator.standardDeviation(single), TOLERANCE,
                "one value has no spread");

        assertEquals(0.0, StatisticsCalculator.mean(null), TOLERANCE);
        assertEquals(0.0, StatisticsCalculator.median(null), TOLERANCE);
        assertEquals(0.0, StatisticsCalculator.max(null), TOLERANCE);
    }

    @Test
    @DisplayName("A zero-volatility market never moves and never divides by zero")
    void zeroVolatility_isSafe() {
        PriceGenerator generator = new PriceGenerator(1L);
        Stock frozen = new Stock("FRZ", "FrozenCo", "Testing", "Never moves.",
                50.00, 0.0, 0.0);

        for (int i = 0; i < 500; i++) {
            generator.tick(frozen);
        }

        assertEquals(50.00, frozen.getCurrentPrice(), TOLERANCE);
        assertEquals(0.0, frozen.getPercentChange(), TOLERANCE);
        assertEquals(0.0, StatisticsCalculator.standardDeviation(frozen.getPriceHistory()),
                TOLERANCE);

        assertEquals(0.0,
                StatisticsCalculator.coefficientOfVariation(frozen.getPriceHistory()),
                TOLERANCE);
    }

    @Test
    @DisplayName("Formatters put the minus sign before the dollar sign")
    void formatters_handleNegativesAndZero() {
        assertEquals("$1,234.50", Formatters.money(1234.5));
        assertEquals("-$1,234.50", Formatters.money(-1234.5),
                "the minus goes before the $, not after it");
        assertEquals("$0.00", Formatters.money(0));

        assertEquals("+$400.00", Formatters.signedMoney(400));
        assertEquals("-$30.00", Formatters.signedMoney(-30));
        assertEquals("+$0.00", Formatters.signedMoney(0));

        assertEquals("+2.40%", Formatters.percent(2.4));
        assertEquals("-1.10%", Formatters.percent(-1.1));
        assertEquals("+0.00%", Formatters.percent(0),
                "keeping the + on zero keeps a column aligned");

        assertEquals("–", Formatters.shares(0));
        assertEquals("1,200", Formatters.shares(1200));

        assertEquals("gain", Formatters.signClass(1));
        assertEquals("loss", Formatters.signClass(-1));
        assertEquals("neutral", Formatters.signClass(0));

        assertEquals("", Formatters.truncate(null, 5), "null must not throw");
        assertEquals("abc", Formatters.truncate("abc", 10), "short text is untouched");
    }

    @Test
    @DisplayName("Asking for a game before one exists fails loudly")
    void requireGame_throwsRatherThanReturningNull() {
        org.mossimo.finalprojectsem3final.app.AppContext context = new org.mossimo.finalprojectsem3final.app.AppContext();

        assertFalse(context.hasGame());

        IllegalStateException thrown =
                assertThrows(IllegalStateException.class, context::requireGame);
        assertTrue(thrown.getMessage().contains("No game in progress"));

        context.startNewGame();
        assertTrue(context.hasGame());
        assertNotNull(context.requireGame());
    }

    @Test
    @DisplayName("Turning news events off actually reaches the new game")
    void settingsEventsSwitch_reachesTheGameAndSurvivesRestart() {
        org.mossimo.finalprojectsem3final.app.AppContext context = new org.mossimo.finalprojectsem3final.app.AppContext();

        context.setEventsEnabled(false);

        Game game = context.startNewGame();
        assertFalse(game.getConfig().isEventsEnabled(),
                "the events setting must reach the game it configures");

        Game again = game.restart();
        assertFalse(again.getConfig().isEventsEnabled(),
                "restart must keep the events setting, not reset it");

        context.setEventsEnabled(true);
        assertTrue(context.startNewGame().getConfig().isEventsEnabled(),
                "turning events back on must reach the game as well");
    }
}
