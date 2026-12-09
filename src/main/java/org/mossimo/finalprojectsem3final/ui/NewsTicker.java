package org.mossimo.finalprojectsem3final.ui;

import org.mossimo.finalprojectsem3final.model.NewsEvent;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.Duration;

/**
 * The news strip on the dashboard
 *
 * <p>A new headline appears at full brightness with a green or red arrow, stays
 * for six seconds, then fades to a dim state so it does not distract
 */
public class NewsTicker extends HBox {
    private static final Duration HOLD = Duration.seconds(6);

    private static final Duration FADE = Duration.seconds(1.5);

    private static final double DIM_OPACITY = 0.35;

    private final Label markerLabel = new Label();
    private final Label headlineLabel = new Label();

    private SequentialTransition animation;

    /** Builds the ticker in its idle state */
    public NewsTicker() {
        setSpacing(10);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("news-ticker");

        markerLabel.getStyleClass().add("mono");

        headlineLabel.getStyleClass().add("news-headline");
        headlineLabel.setWrapText(true);
        HBox.setHgrow(headlineLabel, Priority.ALWAYS);

        getChildren().addAll(markerLabel, headlineLabel);

        showIdle();
    }

    /**
     * Displays a headline and restarts the fade
     *
     * @param event the news to show, ignored if null
     */
    public void show(NewsEvent event) {
        if (event == null) {
            return;
        }

        markerLabel.setText(event.isPositive() ? "▲" : "▼");
        markerLabel.getStyleClass().removeAll("news-good", "news-bad");
        markerLabel.getStyleClass().add(event.isPositive() ? "news-good" : "news-bad");

        headlineLabel.setText(event.getFullText());
        headlineLabel.getStyleClass().removeAll("news-good", "news-bad", "muted-text");
        headlineLabel.getStyleClass().add(event.isPositive() ? "news-good" : "news-bad");

        startFade();
    }

    private void startFade() {
        if (animation != null) {
            animation.stop();
        }

        setOpacity(1.0);

        PauseTransition hold = new PauseTransition(HOLD);

        FadeTransition fade = new FadeTransition(FADE, this);
        fade.setFromValue(1.0);
        fade.setToValue(DIM_OPACITY);

        animation = new SequentialTransition(hold, fade);
        animation.play();
    }

    /** Shows the placeholder text used before any news has happened */
    public void showIdle() {
        markerLabel.setText("·");
        markerLabel.getStyleClass().removeAll("news-good", "news-bad");

        headlineLabel.setText("No news yet. Watch this space.");
        headlineLabel.getStyleClass().removeAll("news-good", "news-bad");
        headlineLabel.getStyleClass().add("muted-text");

        setOpacity(DIM_OPACITY);
    }

    /** Stops the fade animation, called when leaving the dashboard */
    public void stop() {
        if (animation != null) {
            animation.stop();
            animation = null;
        }
    }
}
