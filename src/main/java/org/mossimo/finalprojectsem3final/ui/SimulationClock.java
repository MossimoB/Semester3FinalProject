package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.Simulation;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Drives the simulation in real time with a JavaFX {@code Timeline}
 *
 * <p>Each keyframe advances the simulation one hour and then runs the tick
 * callback so the dashboard can refresh. Changing speed changes the timeline's
 * rate instead of rebuilding it
 */
public class SimulationClock {

    private static final double BASE_SECONDS_PER_TICK = 1.0;

    private final Simulation simulation;
    private final Timeline timeline;

    private ClockSpeed speed = ClockSpeed.NORMAL;

    private Runnable onTick = () -> { };

    private Runnable onFinished = () -> { };

    /**
     * Creates a stopped clock at 1x speed
     *
     * @param simulation the simulation this clock advances
     */
    public SimulationClock(Simulation simulation) {
        this.simulation = simulation;

        this.timeline = new Timeline(new KeyFrame(Duration.seconds(BASE_SECONDS_PER_TICK),
                event -> handleTick()));
        this.timeline.setCycleCount(Animation.INDEFINITE);

        applySpeed();
    }

    private void handleTick() {
        simulation.tick();

        onTick.run();

        if (simulation.isFinished()) {
            stop();
            onFinished.run();
        }
    }

    /** Starts time, unless the game has already finished */
    public void play() {
        if (simulation.isFinished()) {
            return;
        }
        simulation.start();
        timeline.play();
    }

    /** Stops time, keeping the current position */
    public void pause() {
        simulation.pause();
        timeline.pause();
    }

    /** Plays if paused, pauses if playing */
    public void toggle() {
        if (isRunning()) {
            pause();
        } else {
            play();
        }
    }

    /** Stops the timeline completely, used when leaving the dashboard or at the end */
    public void stop() {
        timeline.stop();
        simulation.pause();
    }

    /** {@return the new speed after moving to the next one} */
    public ClockSpeed cycleSpeed() {
        speed = speed.next();
        applySpeed();
        return speed;
    }

    /**
     * Changes the speed
     *
     * @param speed the speed to run at
     */
    public void setSpeed(ClockSpeed speed) {
        this.speed = speed;
        applySpeed();
    }

    private void applySpeed() {
        timeline.setRate(speed.getMultiplier());
    }

    /**
     * Sets what runs after each simulated hour
     *
     * @param onTick code to run after every simulated hour, or null for nothing
     */
    public void setOnTick(Runnable onTick) {
        this.onTick = (onTick == null) ? () -> { } : onTick;
    }

    /**
     * Sets what runs when the game ends
     *
     * @param onFinished code to run once when the last hour has passed, or null for nothing
     */
    public void setOnFinished(Runnable onFinished) {
        this.onFinished = (onFinished == null) ? () -> { } : onFinished;
    }

    /** {@return true if time is currently moving} */
    public boolean isRunning() {
        return timeline.getStatus() == Animation.Status.RUNNING;
    }

    /** {@return the current speed} */
    public ClockSpeed getSpeed() {
        return speed;
    }

    /** {@return the text the play button should show right now} */
    public String getPlayPauseLabel() {
        return isRunning() ? "Pause" : "Play";
    }
}
