package wkpm.util;

import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.util.Duration;

public class InactivityManager {

    private final PauseTransition pause;
    private Runnable onTimeout;

    public InactivityManager(int timeoutMinutes) {
        pause = new PauseTransition(Duration.minutes(timeoutMinutes));
        pause.setOnFinished(e -> { if (onTimeout != null) onTimeout.run(); });
    }

    public void setOnTimeout(Runnable action) {
        this.onTimeout = action;
    }

    public void attach(Scene scene) {
        scene.setOnMouseMoved(e -> pause.playFromStart());
        scene.setOnMouseClicked(e -> pause.playFromStart());
        scene.setOnKeyPressed(e -> pause.playFromStart());
        pause.playFromStart();
    }

    public void stop() {
        pause.stop();
    }
}
