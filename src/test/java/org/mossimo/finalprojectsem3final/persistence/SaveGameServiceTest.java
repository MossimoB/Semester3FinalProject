package org.mossimo.finalprojectsem3final.persistence;

import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.Holding;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.SimulationState;
import org.mossimo.finalprojectsem3final.model.Stock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveGameServiceTest {
    private static final double TOLERANCE = 0.001;

    @TempDir
    Path tempDir;

    private SaveGameService service() {
        return new SaveGameService(tempDir.resolve("savegame.json"));
    }

    private Game playedGame(int ticks) {
        Game game = Game.seeded(Difficulty.NORMAL, 84L);
        Simulation simulation = game.getSimulation();
        Portfolio portfolio = game.getPortfolio();

        simulation.start();

        for (int i = 0; i < ticks / 2; i++) {
            simulation.tick();
        }

        portfolio.buy(game.getMarket().findBySymbol("NVT").orElseThrow(), 30, 1, 9);
        portfolio.buy(game.getMarket().findBySymbol("QAI").orElseThrow(), 8, 2, 11);

        for (int i = 0; i < ticks / 2; i++) {
            simulation.tick();
        }

        portfolio.sell(game.getMarket().findBySymbol("QAI").orElseThrow(), 3, 4, 13);

        return game;
    }

    @Test
    @DisplayName("A loaded game has exactly the same prices as the saved one")
    void load_reproducesThePricesExactly() {
        Game original = playedGame(40);
        SaveGameService service = service();

        Game loaded = service.fromJson(service.toJson(original));

        for (Stock originalStock : original.getMarket().getStocks()) {
            Stock loadedStock = loaded.getMarket()
                    .findBySymbol(originalStock.getSymbol()).orElseThrow();

            assertEquals(originalStock.getCurrentPrice(), loadedStock.getCurrentPrice(), TOLERANCE,
                    originalStock.getSymbol() + " came back at a different price");

            assertEquals(originalStock.getPriceHistory(), loadedStock.getPriceHistory(),
                    originalStock.getSymbol() + " came back with a different price history");
        }

        assertEquals(original.getMarket().getMarketIndex(),
                loaded.getMarket().getMarketIndex(), TOLERANCE);
    }

    @Test
    @DisplayName("A loaded game has the same cash, holdings and trade history")
    void load_reproducesThePortfolio() {
        Game original = playedGame(40);
        SaveGameService service = service();

        Game loaded = service.fromJson(service.toJson(original));

        Portfolio before = original.getPortfolio();
        Portfolio after = loaded.getPortfolio();

        assertEquals(before.getCash(), after.getCash(), TOLERANCE);
        assertEquals(before.getStartingCash(), after.getStartingCash(), TOLERANCE);
        assertEquals(before.getHoldings().size(), after.getHoldings().size());
        assertEquals(before.getTradeCount(), after.getTradeCount());

        for (Holding originalHolding : before.getHoldings()) {
            Holding loadedHolding = after.getHolding(originalHolding.getSymbol());

            assertTrue(loadedHolding != null,
                    "lost the holding in " + originalHolding.getSymbol());
            assertEquals(originalHolding.getShares(), loadedHolding.getShares());
            assertEquals(originalHolding.getAverageCost(), loadedHolding.getAverageCost(),
                    TOLERANCE, "the weighted average cost must survive");

            assertEquals(originalHolding.getProfitLoss(), loadedHolding.getProfitLoss(),
                    TOLERANCE);
        }

        assertEquals(before.getTotalValue(), after.getTotalValue(), TOLERANCE,
                "the headline number must match to the cent");
        assertEquals(before.getRealisedProfit(), after.getRealisedProfit(), TOLERANCE);
    }

    @Test
    @DisplayName("A loaded game resumes at the same point on the clock")
    void load_reproducesTheClock() {
        Game original = playedGame(40);
        SaveGameService service = service();

        Game loaded = service.fromJson(service.toJson(original));

        assertEquals(original.getSimulation().getCurrentDay(),
                loaded.getSimulation().getCurrentDay());
        assertEquals(original.getSimulation().getCurrentHour(),
                loaded.getSimulation().getCurrentHour());
        assertEquals(original.getSimulation().getTicksElapsed(),
                loaded.getSimulation().getTicksElapsed());

        assertEquals(SimulationState.PAUSED, loaded.getSimulation().getState(),
                "a loaded game must start paused");

        assertEquals(original.getConfig().getSeed(), loaded.getConfig().getSeed());
        assertEquals(original.getConfig().getDifficulty(), loaded.getConfig().getDifficulty());
    }

    @Test
    @DisplayName("A loaded game can be played on and still ends correctly")
    void load_canBePlayedToTheEnd() {
        Game original = playedGame(40);
        SaveGameService service = service();

        Game loaded = service.fromJson(service.toJson(original));
        Simulation simulation = loaded.getSimulation();

        simulation.start();
        int extraTicks = 0;
        while (!simulation.isFinished() && extraTicks < 1000) {
            simulation.tick();
            extraTicks++;
        }

        assertTrue(simulation.isFinished(), "a loaded game must still be able to finish");
        assertEquals(10, simulation.getCurrentDay(), "it still ends on day 10");

        assertEquals(40, extraTicks, "a loaded game has the right amount of time left");
    }

    @Test
    @DisplayName("save writes a file, saveExists finds it, delete removes it")
    void fileLifecycle() throws IOException {
        SaveGameService service = service();

        assertFalse(service.saveExists(), "nothing saved yet");

        service.save(playedGame(24));

        assertTrue(service.saveExists());
        assertTrue(Files.size(service.getSaveFile()) > 0);

        String contents = Files.readString(service.getSaveFile());
        assertTrue(contents.contains("\"seed\""));
        assertTrue(contents.contains("\"holdings\""));
        assertTrue(contents.contains("NVT"));

        Game reloaded = service.load();
        assertEquals(24, reloaded.getSimulation().getTicksElapsed());

        service.delete();
        assertFalse(service.saveExists(), "delete should remove the file");

        service.delete();
    }

    @Test
    @DisplayName("A corrupt or future-version save fails with a clear message")
    void badSaves_failClearly() {
        SaveGameService service = service();

        assertThrows(JsonParser.JsonException.class,
                () -> service.fromJson("{\"formatVersion\": 1, \"config\":"));

        String futureSave = new JsonWriter()
                .beginObject()
                .field("formatVersion", SaveGameService.SAVE_FORMAT_VERSION + 5)
                .endObject()
                .toString();

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.fromJson(futureSave));
        assertTrue(thrown.getMessage().contains("newer version"),
                "the message should explain why, was: " + thrown.getMessage());

        Game original = playedGame(16);
        String tampered = service.toJson(original).replace("\"NVT\"", "\"GONE\"");

        Game loaded = service.fromJson(tampered);
        assertFalse(loaded.getPortfolio().getHoldings().stream()
                        .anyMatch(h -> h.getSymbol().equals("GONE")),
                "an unknown company should be skipped, not invented");

        assertTrue(loaded.getPortfolio().getCash() > 0);
        assertEquals(16, loaded.getSimulation().getTicksElapsed());
    }
}
