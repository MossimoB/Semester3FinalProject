package org.mossimo.finalprojectsem3final.persistence;

import org.mossimo.finalprojectsem3final.model.HighScore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the high score table.
 */
public class HighScoreService {
    /** How many runs are kept. Older, worse runs fall off the bottom. */
    public static final int MAX_SCORES = 20;

    private final Path scoresFile;

    public HighScoreService() {
        this(SaveGameService.defaultSaveDirectory().resolve("highscores.json"));
    }

    public HighScoreService(Path scoresFile) {
        this.scoresFile = scoresFile;
    }

    /* =========================================================================
     * READING
     * ====================================================================== */

    /**
     * Every recorded score, best first.
     *
     * @return an empty list if the file is missing or unreadable. Never null.
     */
    public List<HighScore> load() {
        if (!Files.isRegularFile(scoresFile)) {
            return new ArrayList<>();
        }

        try {
            return parse(Files.readString(scoresFile));
        } catch (IOException | JsonParser.JsonException e) {
            // See the note in the file header on failing quietly.
            return new ArrayList<>();
        }
    }

    /** Parses the document. Separated from the file read so it is testable. */
    public List<HighScore> parse(String json) {
        Map<String, Object> root = JsonParser.parseObject(json);
        List<HighScore> scores = new ArrayList<>();

        for (Object entry : JsonParser.getArray(root, "scores")) {
            Map<String, Object> scoreJson = JsonParser.asObject(entry);

            scores.add(new HighScore(
                    JsonParser.getString(scoreJson, "difficulty", "NORMAL"),
                    JsonParser.getDouble(scoreJson, "startingCash", 10_000),
                    JsonParser.getDouble(scoreJson, "finalValue", 0),
                    JsonParser.getDouble(scoreJson, "returnPercent", 0),
                    JsonParser.getDouble(scoreJson, "marketReturnPercent", 0),
                    JsonParser.getBoolean(scoreJson, "won", false),
                    JsonParser.getInt(scoreJson, "tradeCount", 0),
                    JsonParser.getLong(scoreJson, "seed", 0),
                    JsonParser.getString(scoreJson, "playedAt", "")));
        }

        sort(scores);
        return scores;
    }

    /* =========================================================================
     * WRITING
     * ====================================================================== */

    /**
     * Adds a score and writes the table back.
     *
     * @return the position it landed in, 1 for the best, or -1 if it did not
     *         make the table. The results screen uses this to say "new personal
     *         best" when it comes back 1.
     */
    public int record(HighScore score) {
        List<HighScore> scores = load();
        scores.add(score);
        sort(scores);

        // Trim before working out the position, so a score that only made the
        // list by pushing itself past the limit is reported as not qualifying.
        if (scores.size() > MAX_SCORES) {
            scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
        }

        int position = scores.indexOf(score);

        try {
            Files.createDirectories(scoresFile.getParent());
            Files.writeString(scoresFile, toJson(scores));
        } catch (IOException e) {
            // Quietly. See the file header.
            return -1;
        }

        return position < 0 ? -1 : position + 1;
    }

    /** Builds the document. Separated from the file write so it is testable. */
    public String toJson(List<HighScore> scores) {
        JsonWriter writer = new JsonWriter();

        writer.beginObject()
                .field("formatVersion", 1)
                .name("scores").beginArray();

        for (HighScore score : scores) {
            writer.beginObject()
                    .field("difficulty", score.getDifficulty())
                    .field("startingCash", score.getStartingCash())
                    .field("finalValue", score.getFinalValue())
                    .field("returnPercent", score.getReturnPercent())
                    .field("marketReturnPercent", score.getMarketReturnPercent())
                    .field("won", score.isWon())
                    .field("tradeCount", score.getTradeCount())
                    .field("seed", score.getSeed())
                    .field("playedAt", score.getPlayedAt())
                    .endObject();
        }

        writer.endArray().endObject();
        return writer.toString();
    }

    /** Wipes the table. Wired to a button on the high scores screen. */
    public void clear() {
        try {
            Files.deleteIfExists(scoresFile);
        } catch (IOException e) {
            // Quietly.
        }
    }

    public Path getScoresFile() {
        return scoresFile;
    }

    /* =========================================================================
     * SORTING
     * ====================================================================== */

    /**
     * Orders the table: wins first, then by how far the market was beaten.
     *
     * <p>Sorting by raw return would be wrong. Making 30% in a market that rose
     * 28% is a worse performance than making 10% in a market that fell 5%, and
     * raw return ranks them backwards. {@link HighScore#getAlpha()} is the
     * number that measures the player rather than the market.</p>
     */
    private static void sort(List<HighScore> scores) {
        scores.sort(Comparator
                .comparing(HighScore::isWon).reversed()
                .thenComparing(Comparator.comparingDouble(HighScore::getAlpha).reversed()));
    }
}
