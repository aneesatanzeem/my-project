package arcadepro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;

/**
 * Installs a global AWT mouse listener so any AbstractButton (including
 * NeonButton) plays the hoverAndClick SFX on hover-enter and press.
 * Plays once per call; AudioManager throttles rapid repeats.
 */
public final class UIAudioInstaller {
    private UIAudioInstaller() {}

    public static void install() {
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override public void eventDispatched(AWTEvent ev) {
                if (!(ev instanceof MouseEvent me)) return;
                Object src = me.getSource();
                if (!(src instanceof AbstractButton btn)) return;
                if (!btn.isEnabled() || !btn.isShowing()) return;
                int id = me.getID();
                if (id == MouseEvent.MOUSE_ENTERED || id == MouseEvent.MOUSE_PRESSED) {
                    AudioManager.get().playHoverClick();
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }
}
