package org.mossimo.finalprojectsem3final.persistence;

import org.mossimo.finalprojectsem3final.model.Difficulty;
import org.mossimo.finalprojectsem3final.model.Game;
import org.mossimo.finalprojectsem3final.model.GameConfig;
import org.mossimo.finalprojectsem3final.model.Portfolio;
import org.mossimo.finalprojectsem3final.model.Simulation;
import org.mossimo.finalprojectsem3final.model.SimulationState;
import org.mossimo.finalprojectsem3final.model.Transaction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Saves and loads a game in progress as JSON
 *
 * <p>The market is not stored. Only the seed and the number of hours played are
 * saved, and loading rebuilds the market by replaying those hours from the
 * same seed, which reproduces every price exactly. Cash, holdings and trades
 * came from the player, so those are stored directly
 */
public class SaveGameService {
    /** Bumped whenever the file layout changes, so an older game can refuse a newer file */
    public static final int SAVE_FORMAT_VERSION = 1;

    private final Path saveFile;

    /** Uses the default file, {@code ~/.stocksim/savegame.json} */
    public SaveGameService() {
        this(defaultSaveDirectory().resolve("savegame.json"));
    }

    /**
     * Uses a specific save file
     *
     * @param saveFile where to read and write, used by tests to point at a temporary file
     */
    public SaveGameService(Path saveFile) {
        this.saveFile = saveFile;
    }

    /** {@return the {@code .stocksim} folder in the user's home directory} */
    public static Path defaultSaveDirectory() {
        return Path.of(System.getProperty("user.home"), ".stocksim");
    }

    /**
     * Writes the game to the save file, creating the folder if needed
     *
     * @param game the game to save
     * @throws IOException if the file cannot be written
     */
    public void save(Game game) throws IOException {
        Files.createDirectories(saveFile.getParent());
        Files.writeString(saveFile, toJson(game));
    }

    /**
      * Turns a game into save file text
      *
     * @param game the game to describe
     * @return the save file contents
     */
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

    /** {@return true if there is a save file to load} */
    public boolean saveExists() {
        return Files.isRegularFile(saveFile);
    }

    /**
     * Reads the save file and rebuilds the game
     *
     * @return the restored game, paused
     * @throws IOException if the file cannot be read
     */
    public Game load() throws IOException {
        return fromJson(Files.readString(saveFile));
    }

    /**
     * Rebuilds a game from save file text: recreates the market from the seed,
     * replays the saved number of hours, then restores cash, holdings, trades and
     * the clock. A game saved while running comes back paused
     *
     * @param json the save file contents
     * @return the restored game
     * @throws IllegalStateException if the file was written by a newer version
     */
    public Game fromJson(String json) {
        Map<String, Object> root = JsonParser.parseObject(json);

        int version = JsonParser.getInt(root, "formatVersion", 0);
        if (version > SAVE_FORMAT_VERSION) {
            throw new IllegalStateException(
                    "This save was written by a newer version of StockSim (format "
                            + version + ", this version understands " + SAVE_FORMAT_VERSION + ").");
        }

        Map<String, Object> configJson = JsonParser.asObject(root.get("config"));

        Difficulty difficulty = parseDifficulty(
                JsonParser.getString(configJson, "difficulty", "NORMAL"));

        GameConfig config = new GameConfig(
                difficulty,
                JsonParser.getInt(configJson, "totalDays", difficulty.getTotalDays()),
                JsonParser.getInt(configJson, "marketOpenHour", GameConfig.DEFAULT_MARKET_OPEN_HOUR),
                JsonParser.getInt(configJson, "marketCloseHour", GameConfig.DEFAULT_MARKET_CLOSE_HOUR),
                JsonParser.getLong(configJson, "seed", 0L),
                JsonParser.getBoolean(configJson, "eventsEnabled", true));

        Game game = Game.create(config);
        Simulation simulation = game.getSimulation();

        Map<String, Object> simulationJson = JsonParser.asObject(root.get("simulation"));
        int ticksElapsed = JsonParser.getInt(simulationJson, "ticksElapsed", 0);

        simulation.start();
        for (int i = 0; i < ticksElapsed; i++) {
            simulation.tick();
        }

        Map<String, Object> portfolioJson = JsonParser.asObject(root.get("portfolio"));
        Portfolio portfolio = game.getPortfolio();

        portfolio.restoreCash(JsonParser.getDouble(portfolioJson, "cash",
                config.getStartingCash()));

        for (Object entry : JsonParser.getArray(portfolioJson, "holdings")) {
            Map<String, Object> holdingJson = JsonParser.asObject(entry);

            String symbol = JsonParser.getString(holdingJson, "symbol", "");
            int shares = JsonParser.getInt(holdingJson, "shares", 0);
            double averageCost = JsonParser.getDouble(holdingJson, "averageCost", 0);

            if (shares <= 0) {
                continue;
            }

            game.getMarket().findBySymbol(symbol).ifPresent(stock ->
                    portfolio.restoreHolding(stock, shares, averageCost));
        }

        for (Object entry : JsonParser.getArray(portfolioJson, "transactions")) {
            Map<String, Object> transactionJson = JsonParser.asObject(entry);

            Transaction.Type type = "SELL".equals(
                    JsonParser.getString(transactionJson, "type", "BUY"))
                    ? Transaction.Type.SELL
                    : Transaction.Type.BUY;

            portfolio.restoreTransaction(new Transaction(
                    type,
                    JsonParser.getString(transactionJson, "symbol", "?"),
                    JsonParser.getString(transactionJson, "companyName", "?"),
                    JsonParser.getInt(transactionJson, "shares", 0),
                    JsonParser.getDouble(transactionJson, "pricePerShare", 0),
                    JsonParser.getInt(transactionJson, "day", 1),
                    JsonParser.getInt(transactionJson, "hour", 9),
                    JsonParser.getDouble(transactionJson, "realisedProfit", 0)));
        }

        SimulationState state = parseState(
                JsonParser.getString(simulationJson, "state", "PAUSED"));

        simulation.restoreClock(
                JsonParser.getInt(simulationJson, "currentDay", simulation.getCurrentDay()),
                JsonParser.getInt(simulationJson, "currentHour", simulation.getCurrentHour()),
                state == SimulationState.RUNNING ? SimulationState.PAUSED : state);

        return game;
    }

    /**
     * Removes the save file, called when a game finishes
     *
     * @throws IOException if the file exists but cannot be deleted
     */
    public void delete() throws IOException {
        Files.deleteIfExists(saveFile);
    }

    /** {@return the file this service reads and writes} */
    public Path getSaveFile() {
        return saveFile;
    }

    private static Difficulty parseDifficulty(String name) {
        for (Difficulty difficulty : Difficulty.values()) {
            if (difficulty.name().equals(name)) {
                return difficulty;
            }
        }
        return Difficulty.NORMAL;
    }

    private static SimulationState parseState(String name) {
        for (SimulationState state : SimulationState.values()) {
            if (state.name().equals(name)) {
                return state;
            }
        }
        return SimulationState.PAUSED;
    }
}
