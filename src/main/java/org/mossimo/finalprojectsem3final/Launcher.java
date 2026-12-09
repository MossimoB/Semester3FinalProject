package org.mossimo.finalprojectsem3final;

import javafx.application.Application;

/**
 * Plain entry point that does not extend Application
 *
 * <p>IDE run configurations and packaged jars can start this class even when the
 * JavaFX runtime is on the classpath instead of the module path
 */
public class Launcher {
    /**
     * Hands control to JavaFX, which then calls {@link Main#start}
     *
     * @param args command line arguments, passed through unchanged
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
