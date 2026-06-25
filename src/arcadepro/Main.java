package arcadepro;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppFrame frame = new AppFrame();
            frame.setVisible(true);
            // Initialize centralized audio and start background music.
            AudioManager.get().startBackground();
            // Global hover / click SFX across the whole UI.
            UIAudioInstaller.install();
            Runtime.getRuntime().addShutdownHook(
                new Thread(() -> AudioManager.get().dispose()));
        });
    }
}
