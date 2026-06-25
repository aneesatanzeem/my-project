package arcadepro;

import java.awt.*;

public class Theme {
    // Colors
    public static final Color BG_DARK      = new Color(2, 8, 24);
    public static final Color BG_PANEL     = new Color(5, 15, 45);
    public static final Color BG_CARD      = new Color(8, 20, 55);
    public static final Color BORDER       = new Color(0, 120, 180);
    public static final Color NEON_CYAN    = new Color(0, 210, 255);
    public static final Color NEON_PINK    = new Color(255, 0, 110);
    public static final Color NEON_YELLOW  = new Color(255, 190, 0);
    public static final Color NEON_GREEN   = new Color(57, 255, 20);
    public static final Color NEON_BLUE    = new Color(30, 100, 255);
    public static final Color NEON_PURPLE  = new Color(160, 50, 255);
    public static final Color TEXT_PRIMARY = new Color(210, 235, 255);
    public static final Color TEXT_DIM     = new Color(80, 130, 170);
    public static final Color ERROR_RED    = new Color(255, 60, 80);
    public static final Color SUCCESS_GRN  = new Color(57, 220, 20);

    // Fonts — fallback to monospaced if system fonts missing
    public static Font FONT_TITLE(float size) {
        return new Font("Courier New", Font.BOLD, (int) size);
    }
    public static Font FONT_MONO(float size) {
        return new Font("Courier New", Font.PLAIN, (int) size);
    }
    public static Font FONT_LABEL(float size) {
        return new Font("Courier New", Font.BOLD, (int) size);
    }
    public static Font FONT_BODY(float size) {
        return new Font("SansSerif", Font.PLAIN, (int) size);
    }
}
