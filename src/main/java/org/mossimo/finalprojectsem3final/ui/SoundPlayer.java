package org.mossimo.finalprojectsem3final.ui;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Plays the background music and the end of game sounds
 *
 * <p>The music plays during the intro and on the results screen, and stops as
 * soon as a game is on screen. The results screen first plays a chime for a win
 * or an error sound for a loss, then starts the music
 *
 * <p>Sound is never allowed to break the game. If a file is missing or the
 * computer has no audio device, the methods do nothing
 */
public final class SoundPlayer {

    private static final String AUDIO_FOLDER = "/org/mossimo/finalprojectsem3final/audio/";

    /** The background song, already trimmed to start at the right moment */
    private static final String MUSIC_FILE = "legacy.mp3";

    /** The chime played when the player reaches the target */
    private static final String WIN_FILE = "win.wav";

    /** The error sound played when the player misses the target */
    private static final String LOSE_FILE = "lose.wav";

    private static final double MUSIC_VOLUME = 0.6;

    private static MediaPlayer music;

    private static MediaPlayer effect;

    private SoundPlayer() {
    }

    /**
     * Starts the background music from the beginning and loops it
     *
     * <p>Does nothing if the music is already playing
     */
    public static void playMusic() {
        if (music != null) {
            return;
        }
        music = create(MUSIC_FILE);
        if (music == null) {
            return;
        }
        music.setVolume(MUSIC_VOLUME);
        music.setCycleCount(MediaPlayer.INDEFINITE);
        music.play();
    }

    /**
     * Stops the background music and any end of game sound
     */
    public static void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
        if (effect != null) {
            effect.stop();
            effect.dispose();
            effect = null;
        }
    }

    /**
     * Plays the chime or the error sound for a finished game, then the music
     *
     * @param reachedTarget true if the player reached the target value
     */
    public static void playGameOver(boolean reachedTarget) {
        stopMusic();
        effect = create(reachedTarget ? WIN_FILE : LOSE_FILE);
        if (effect == null) {
            playMusic();
            return;
        }
        effect.setOnEndOfMedia(SoundPlayer::playMusic);
        effect.setOnError(SoundPlayer::playMusic);
        effect.play();
    }

    /**
     * Loads one sound file from the audio folder
     *
     * @param fileName the file name inside the audio folder
     * @return a ready player, or null if the sound could not be loaded
     */
    private static MediaPlayer create(String fileName) {
        try {
            URL url = SoundPlayer.class.getResource(AUDIO_FOLDER + fileName);
            if (url == null) {
                return null;
            }
            MediaPlayer player = new MediaPlayer(new Media(url.toExternalForm()));
            player.setOnError(() -> { });
            return player;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
