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
     *
     * <p>This, not the raw return, is the number that measures skill. Making 30%
     * in a market that rose 28% is a worse performance than making 10% in a
     * market that fell 5%, and sorting by raw return would rank them the wrong
     * way round.</p>
     */
    public double getAlpha() {
        return returnPercent - marketReturnPercent;
    }

    public boolean beatTheMarket() {
        return getAlpha() > 0;
    }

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

    public double getStartingCash() {
        return startingCash;
    }

    public double getFinalValue() {
        return finalValue;
    }

    public double getReturnPercent() {
        return returnPercent;
    }

    public double getMarketReturnPercent() {
        return marketReturnPercent;
    }

    public boolean isWon() {
        return won;
    }

    public int getTradeCount() {
        return tradeCount;
    }

    public long getSeed() {
        return seed;
    }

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
