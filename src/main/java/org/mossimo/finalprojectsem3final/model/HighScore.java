package org.mossimo.finalprojectsem3final.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * the record of one completed game for the highscore table
 */
public class HighScore {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String difficulty;
    private final double startingCash;
    private final double finalValue;
    private final double returnPercent;

    /** The market index for that run, so skill can be separated from luck. */
    private final double marketReturnPercent;

    private final boolean won;
    private final int tradeCount;
    private final long seed;
    private final String playedAt;

    /**
      * Creates a score from explicit values, used when loading the scores file
      *
     * @param difficulty          the difficulty's enum name
     * @param startingCash        cash at the start
     * @param finalValue          total value at the end
     * @param returnPercent       the player's return
     * @param marketReturnPercent the market index for the same run
     * @param won                 whether the target was reached
     * @param tradeCount          how many trades were made
     * @param seed                the seed, so the run can be replayed
     * @param playedAt            when the game finished
     */
    public HighScore(String difficulty, double startingCash, double finalValue,
                     double returnPercent, double marketReturnPercent,
                     boolean won, int tradeCount, long seed, String playedAt) {
        this.difficulty = difficulty;
        this.startingCash = startingCash;
        this.finalValue = finalValue;
        this.returnPercent = returnPercent;
        this.marketReturnPercent = marketReturnPercent;
        this.won = won;
        this.tradeCount = tradeCount;
        this.seed = seed;
        this.playedAt = playedAt;
    }

    /** Builds a score from a finished game. */
    public static HighScore from(Game game) {
        Portfolio portfolio = game.getPortfolio();
        Simulation simulation = game.getSimulation();

        return new HighScore(
                game.getConfig().getDifficulty().name(),
                portfolio.getStartingCash(),
                portfolio.getTotalValue(),
                portfolio.getReturnPercent(),
                game.getMarket().getMarketIndex(),
                simulation.hasWon(),
                portfolio.getTradeCount(),
                game.getConfig().getSeed(),
                LocalDateTime.now().format(STAMP));
    }

    /**
     * How far the player beat the market by, in percentage points.
     */
    public double getAlpha() {
        return returnPercent - marketReturnPercent;
    }

    /** {@return true if the player's return was higher than the market's} */
    public boolean beatTheMarket() {
        return getAlpha() > 0;
    }

    /** {@return the difficulty's enum name} */
    public String getDifficulty() {
        return difficulty;
    }

    /** The friendly name, e.g. "Normal". Falls back to the raw value. */
    public String getDifficultyDisplayName() {
        for (Difficulty value : Difficulty.values()) {
            if (value.name().equals(difficulty)) {
                return value.getDisplayName();
            }
        }
        return difficulty;
    }

    /** {@return cash at the start} */
    public double getStartingCash() {
        return startingCash;
    }

    /** {@return total value at the end} */
    public double getFinalValue() {
        return finalValue;
    }

    /** {@return the player's return, in percent} */
    public double getReturnPercent() {
        return returnPercent;
    }

    /** {@return the market index for the same run, in percent} */
    public double getMarketReturnPercent() {
        return marketReturnPercent;
    }

    /** {@return true if the target was reached} */
    public boolean isWon() {
        return won;
    }

    /** {@return how many trades were made} */
    public int getTradeCount() {
        return tradeCount;
    }

    /** {@return the seed the game was played with} */
    public long getSeed() {
        return seed;
    }

    /** {@return when the game finished, as {@code yyyy-MM-dd HH:mm}} */
    public String getPlayedAt() {
        return playedAt;
    }

    @Override
    public String toString() {
        return String.format("%s  %s  %+.2f%%  (market %+.2f%%)  %s",
                playedAt, difficulty, returnPercent, marketReturnPercent,
                won ? "WON" : "lost");
    }
}
