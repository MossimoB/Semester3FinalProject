package org.mossimo.finalprojectsem3final;

import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Holding;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Stock;
import org.mossimo.finalprojectsem3final.model.Transaction;
import org.mossimo.finalprojectsem3final.persistence.HighScoreService;
import org.mossimo.finalprojectsem3final.persistence.SaveGameService;
import org.mossimo.finalprojectsem3final.model.HighScore;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationTest {
    private static final double TOLERANCE = 0.01;

    @TempDir
    Path tempDir;

    private Game playFullGame(long seed, Difficulty difficulty) {
        Game game = Game.seededNoEvents(difficulty, seed);
        Simulation simulation = game.getSimulation();
        Portfolio portfolio = game.getPortfolio();

        simulation.start();

        double budget = portfolio.getCash() / 4;
        for (String symbol : List.of("NVT", "GRG", "MDC")) {
            Stock stock = game.getMarket().findBySymbol(symbol).orElseThrow();
            portfolio.buy(stock, (int) (budget / stock.getCurrentPrice()), 1, 9);
        }

        int tick = 0;
        while (!simulation.isFinished()) {
            simulation.tick();
            tick++;

            if (tick % 20 == 0) {
                Stock stock = game.getMarket().findBySymbol("MDC").orElseThrow();
                if (portfolio.getSharesOwned("MDC") >= 5) {
                    portfolio.sell(stock, 5, simulation.getCurrentDay(),
                            simulation.getCurrentHour());
                }
            }
        }
        return game;
    }

    @Test
    @DisplayName("Cash plus holdings always equals total value")
    void totalValue_isAlwaysCashPlusHoldings() {
        Game game = Game.seededNoEvents(Difficulty.NORMAL, 84L);
        Simulation simulation = game.getSimulation();
        Portfolio portfolio = game.getPortfolio();

        simulation.start();

        for (int i = 0; i < 80; i++) {
            simulation.tick();

            if (i % 7 == 0) {
                Stock stock = game.getMarket().getStocks().get(i % game.getMarket().size());
                portfolio.buy(stock, 3, simulation.getCurrentDay(), simulation.getCurrentHour());
            }
            if (i % 11 == 0) {
                Stock stock = game.getMarket().getStocks().get(i % game.getMarket().size());
                portfolio.sell(stock, 1, simulation.getCurrentDay(), simulation.getCurrentHour());
            }

            assertEquals(portfolio.getCash() + portfolio.getHoldingsValue(),
                    portfolio.getTotalValue(), TOLERANCE,
                    "the identity broke on tick " + i);
        }
    }

    @Test
    @DisplayName("Every holding's value equals its shares times the live price")
    void holdingValues_matchTheMarket() {
        Game game = playFullGame(84L, Difficulty.NORMAL);

        double sum = 0;
        for (Holding holding : game.getPortfolio().getHoldings()) {
            double expected = holding.getShares() * holding.getStock().getCurrentPrice();

            assertEquals(expected, holding.getCurrentValue(), TOLERANCE,
                    holding.getSymbol() + " is valued wrongly");

            assertEquals(holding.getCurrentValue() - holding.getCostBasis(),
                    holding.getProfitLoss(), TOLERANCE);

            sum += holding.getCurrentValue();
        }

        assertEquals(sum, game.getPortfolio().getHoldingsValue(), TOLERANCE,
                "the holdings total must be the sum of the parts");
    }

    @Test
    @DisplayName("Cash movements match the trade history exactly")
    void cash_reconcilesAgainstTheTradeHistory() {
        Game game = playFullGame(84L, Difficulty.NORMAL);
        Portfolio portfolio = game.getPortfolio();

        double replayedCash = portfolio.getStartingCash();

        for (Transaction transaction : portfolio.getTransactions()) {
            replayedCash += transaction.isBuy() ? -transaction.getTotal() : transaction.getTotal();
        }

        assertEquals(replayedCash, portfolio.getCash(), TOLERANCE,
                "cash does not match the trade history, so money appeared or vanished");
    }

    @Test
    @DisplayName("A hundred games at every difficulty all finish correctly")
    void manyGames_allFinishCleanly() {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int seed = 0; seed < 100; seed++) {
                Game game = Game.seeded(difficulty, seed);
                Simulation simulation = game.getSimulation();
                simulation.start();

                int ticks = 0;
                while (!simulation.isFinished() && ticks < 500) {
                    simulation.tick();
                    ticks++;
                }

                assertTrue(simulation.isFinished(),
                        difficulty + " seed " + seed + " never finished");
                assertEquals(80, ticks, difficulty + " seed " + seed + " took " + ticks);
                assertEquals(10, simulation.getCurrentDay());
                assertEquals(1.0, simulation.getProgress(), 0.001);

                for (Stock stock : game.getMarket().getStocks()) {
                    assertTrue(stock.getCurrentPrice() >= Stock.MINIMUM_PRICE
                                    && !Double.isNaN(stock.getCurrentPrice()),
                            difficulty + " seed " + seed + ": " + stock.getSymbol()
                                    + " ended at " + stock.getCurrentPrice());
                }
            }
        }
    }

    @Test
    @DisplayName("Save, load, finish: the result is the same either way")
    void savingMidGame_doesNotChangeTheOutcome() {
        SaveGameService service = new SaveGameService(tempDir.resolve("save.json"));

        Game straight = Game.seededNoEvents(Difficulty.NORMAL, 42L);
        straight.getSimulation().start();
        Stock target = straight.getMarket().findBySymbol("NVT").orElseThrow();
        straight.getPortfolio().buy(target, 40, 1, 9);
        while (!straight.getSimulation().isFinished()) {
            straight.getSimulation().tick();
        }

        Game interrupted = Game.seededNoEvents(Difficulty.NORMAL, 42L);
        interrupted.getSimulation().start();
        interrupted.getPortfolio().buy(
                interrupted.getMarket().findBySymbol("NVT").orElseThrow(), 40, 1, 9);
        for (int i = 0; i < 40; i++) {
            interrupted.getSimulation().tick();
        }

        Game resumed = service.fromJson(service.toJson(interrupted));
        resumed.getSimulation().start();
        while (!resumed.getSimulation().isFinished()) {
            resumed.getSimulation().tick();
        }

        assertEquals(straight.getPortfolio().getTotalValue(),
                resumed.getPortfolio().getTotalValue(), TOLERANCE,
                "saving mid-game changed the final result");

        assertEquals(straight.getMarket().getMarketIndex(),
                resumed.getMarket().getMarketIndex(), TOLERANCE);
    }

    @Test
    @DisplayName("A finished game produces a recordable high score")
    void finishedGame_producesAValidHighScore() {
        HighScoreService service = new HighScoreService(tempDir.resolve("scores.json"));

        Game game = playFullGame(84L, Difficulty.NORMAL);
        HighScore score = HighScore.from(game);

        assertEquals(game.getPortfolio().getTotalValue(), score.getFinalValue(), TOLERANCE);
        assertEquals(game.getPortfolio().getReturnPercent(), score.getReturnPercent(), TOLERANCE);
        assertEquals(game.getSimulation().hasWon(), score.isWon());
        assertEquals(game.getConfig().getSeed(), score.getSeed());
        assertFalse(score.getPlayedAt().isBlank());

        assertEquals(score.getReturnPercent() - score.getMarketReturnPercent(),
                score.getAlpha(), TOLERANCE);

        int position = service.record(score);
        assertEquals(1, position, "the first score recorded is the best one so far");

        List<HighScore> reloaded = service.load();
        assertEquals(1, reloaded.size());
        assertEquals(score.getFinalValue(), reloaded.get(0).getFinalValue(), TOLERANCE);
        assertEquals(score.getSeed(), reloaded.get(0).getSeed());
    }
}
