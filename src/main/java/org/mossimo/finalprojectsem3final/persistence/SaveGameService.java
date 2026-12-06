package org.mossimo.finalprojectsem3final.persistence;

import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.GameConfig;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.Transaction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SaveGameService {
    public static final int SAVE_FORMAT_VERSION = 1;

    private final Path saveFile;

    public SaveGameService() {
        this(defaultSaveDirectory().resolve("savegame.json"));
    }

    public SaveGameService(Path saveFile) {
        this.saveFile = saveFile;
    }

    public static Path defaultSaveDirectory() {
        return Path.of(System.getProperty("user.home"), ".stocksim");
    }

    public void save(Game game) throws IOException {
        Files.createDirectories(saveFile.getParent());
        Files.writeString(saveFile, toJson(game));
    }

    public String toJson(Game game) {
        GameConfig config = game.getConfig();
        Simulation simulation = game.getSimulation();
        Portfolio portfolio = game.getPortfolio();

        JsonWriter writer = new JsonWriter();

        writer.beginObject()
                .field("formatVersion", SAVE_FORMAT_VERSION)
                .field("savedAt", LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))

                .name("config").beginObject()
                    .field("difficulty", config.getDifficulty().name())
                    .field("totalDays", config.getTotalDays())
                    .field("marketOpenHour", config.getMarketOpenHour())
                    .field("marketCloseHour", config.getMarketCloseHour())
                    .field("seed", config.getSeed())
                    .field("eventsEnabled", config.isEventsEnabled())
                .endObject()

                .name("simulation").beginObject()
                    .field("ticksElapsed", simulation.getTicksElapsed())
                    .field("currentDay", simulation.getCurrentDay())
                    .field("currentHour", simulation.getCurrentHour())
                    .field("state", simulation.getState().name())
                .endObject()

                .name("portfolio").beginObject()
                    .field("startingCash", portfolio.getStartingCash())
                    .field("cash", portfolio.getCash())
                    .name("holdings").beginArray();

        game.getPortfolio().getHoldings().forEach(holding ->
                writer.beginObject()
                        .field("symbol", holding.getSymbol())
                        .field("shares", holding.getShares())
                        .field("averageCost", holding.getAverageCost())
                        .endObject());

        writer.endArray()
                .name("transactions").beginArray();

        for (Transaction transaction : portfolio.getTransactions()) {
            writer.beginObject()
                    .field("type", transaction.getType().name())
                    .field("symbol", transaction.getSymbol())
                    .field("companyName", transaction.getCompanyName())
                    .field("shares", transaction.getShares())
                    .field("pricePerShare", transaction.getPricePerShare())
                    .field("day", transaction.getSimulationDay())
                    .field("hour", transaction.getSimulationHour())
                    .field("realisedProfit", transaction.getRealisedProfit())
                    .endObject();
        }

        writer.endArray()
                .endObject()
                .endObject();

        return writer.toString();
    }

    public boolean saveExists() {
        return Files.isRegularFile(saveFile);
    }

    public void delete() throws IOException {
        Files.deleteIfExists(saveFile);
    }

    public Path getSaveFile() {
        return saveFile;
    }
}
