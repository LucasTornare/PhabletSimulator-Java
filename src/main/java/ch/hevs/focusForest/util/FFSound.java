package ch.hevs.focusForest.util;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.InputStream;

/**
 * Utility class responsible for playing short sound effects.
 *
 * <p>
 * Sounds are loaded from the classpath so they work correctly
 * both in the IDE and when the application is packaged as a JAR.
 * </p>
 *
 * <p>
 * This class is designed for simple sound effects (e.g. session finished),
 * not for continuous background music.
 * </p>
 */
public class FFSound {

    /**
     * The currently playing audio clip.
     *
     * <p>
     * Stored as a static field so it can be stopped from anywhere
     * (for example when a focus session ends).
     * </p>
     */
    private static Clip currentClip;

    /**
     * Plays a sound file.
     *
     * <p>
     * If another sound is already playing, it is stopped first
     * to ensure that only one sound plays at a time.
     * </p>
     *
     * @param fileName the sound file name (e.g. "sonnerie.wav")
     */
    public static void play(String fileName) {
        // Stop any previously playing sound
        stop();

        try {
            // Load sound from the classpath
            InputStream audioSrc =
                    FFSound.class.getResourceAsStream("/FocusForest/" + fileName);

            if (audioSrc == null) {
                System.out.println("Sound not found: " + fileName);
                return;
            }

            // Buffer the stream for audio processing
            InputStream bufferedIn = new java.io.BufferedInputStream(audioSrc);
            AudioInputStream audioStream =
                    AudioSystem.getAudioInputStream(bufferedIn);

            /* Create and play the clip
            Clip is used for short sound effects, not background music.
            Load entirly the sound in memory
             */
            currentClip = AudioSystem.getClip();
            currentClip.open(audioStream);
            currentClip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Stops the currently playing sound, if any.
     *
     * <p>
     * This method is safe to call even if no sound is playing.
     * </p>
     */
    public static void stop() {
        try {
            if (currentClip != null && currentClip.isRunning()) {
                currentClip.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
