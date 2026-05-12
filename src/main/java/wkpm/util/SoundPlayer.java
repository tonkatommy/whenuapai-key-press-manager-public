package wkpm.util;

import javafx.scene.media.AudioClip;

public class SoundPlayer {

    private AudioClip successClip;
    private AudioClip errorClip;

    public SoundPlayer() {
        successClip = loadClip("Success.wav");
        errorClip = loadClip("Error.wav");
    }

    private AudioClip loadClip(String name) {
        try {
            var url = getClass().getClassLoader().getResource(name);
            if (url == null) return null;
            return new AudioClip(url.toExternalForm());
        } catch (Exception e) {
            return null;
        }
    }

    public void playSuccess() {
        try { if (successClip != null) successClip.play(); } catch (Exception ignored) {}
    }

    public void playError() {
        try { if (errorClip != null) errorClip.play(); } catch (Exception ignored) {}
    }
}
