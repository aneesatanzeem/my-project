package arcadepro;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Collection of shared styled Swing components */
public class UIComponents {

    // ── Icon loader (resources/source/<name>.png with multi-path fallback) ──
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<>();
    private static final String[] ICON_EXTS = {".png", ".PNG", ".jpg", ".jpeg", ".gif"};

    public static ImageIcon loadIcon(String baseName, int size) {
        String key = baseName + "@" + size;
        if (ICON_CACHE.containsKey(key)) return ICON_CACHE.get(key);
        BufferedImage img = findImage(baseName);
        if (img == null) { ICON_CACHE.put(key, null); return null; }
        Image scaled = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        ImageIcon icon = new ImageIcon(scaled);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    private static BufferedImage findImage(String baseName) {
        String[] dirs = { "/resources/source/", "/source/", "/" };
        // classpath lookup
        for (String d : dirs) for (String ext : ICON_EXTS) {
            try (InputStream in = UIComponents.class.getResourceAsStream(d + baseName + ext)) {
                if (in != null) return ImageIO.read(in);
            } catch (Exception ignored) {}
        }
        // filesystem lookup (running from project dir)
        String[] fsDirs = { "resources/source/", "source/", "resources/", "" };
        for (String d : fsDirs) for (String ext : ICON_EXTS) {
            File f = new File(d + baseName + ext);
            if (f.isFile()) { try { return ImageIO.read(f); } catch (Exception ignored) {} }
        }
        return null;
    }

    // ── Dark panel with glowing border ──────────────────────────────────────
    public static class GlowPanel extends JPanel {
        public Color glowColor;
        private int   arc;

        public GlowPanel(Color glowColor, int arc) {
            this.glowColor = glowColor;
            this.arc       = arc;
            setOpaque(false);
            setBackground(Theme.BG_PANEL);
        }

        public GlowPanel() { this(Theme.NEON_CYAN, 8); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Soft glow behind border
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 18));
            for (int i = 6; i > 0; i--) {
                g2.setStroke(new BasicStroke(i * 2f));
                g2.drawRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, arc, arc);
            }

            // Fill
            g2.setColor(Theme.BG_PANEL);
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, arc, arc);

            // Border
            g2.setColor(glowColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, arc, arc);

            // Top accent line
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 120));
            g2.setStroke(new BasicStroke(1f));
            int pad = 30;
            GradientPaint gp = new GradientPaint(pad, 1, new Color(0,0,0,0), getWidth()/2f, 1,
                    new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 200));
            g2.setPaint(gp);
            g2.drawLine(pad, 2, getWidth() / 2, 2);
            GradientPaint gp2 = new GradientPaint(getWidth()/2f, 1, new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 200),
                    getWidth() - pad, 1, new Color(0,0,0,0));
            g2.setPaint(gp2);
            g2.drawLine(getWidth() / 2, 2, getWidth() - pad, 2);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Styled neon button ──────────────────────────────────────────────────
    public static class NeonButton extends JButton {
        private Color baseColor;
        private boolean hovered = false;

        public NeonButton(String text, Color color) {
            super(text);
            this.baseColor = color;
            setFont(Theme.FONT_LABEL(12f));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(getPreferredSize().width, 40));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public NeonButton(String text) { this(text, Theme.NEON_BLUE); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = hovered
                    ? baseColor.brighter()
                    : new Color(baseColor.getRed()/3, baseColor.getGreen()/3, baseColor.getBlue()/3);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

            // Glow border
            g2.setColor(hovered ? baseColor.brighter() : baseColor);
            g2.setStroke(new BasicStroke(hovered ? 1.8f : 1.2f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Styled text field ───────────────────────────────────────────────────
    public static class NeonField extends JTextField {
        public NeonField(int cols) {
            super(cols);
            setBackground(new Color(0, 30, 70));
            setForeground(Theme.TEXT_PRIMARY);
            setCaretColor(Theme.NEON_CYAN);
            setFont(Theme.FONT_MONO(13f));
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(0, 100, 160), 1, true),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            setSelectionColor(new Color(0, 100, 200));
        }
    }

    // ── Single PIN digit field ──────────────────────────────────────────────
    public static class PinDigit extends JPasswordField {
        public PinDigit() {
            super(1);
            setBackground(new Color(0, 20, 55));
            setForeground(Theme.NEON_CYAN);
            setCaretColor(Theme.NEON_CYAN);
            setFont(Theme.FONT_TITLE(22f));
            setHorizontalAlignment(CENTER);
            setEchoChar('●');
            setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(0, 120, 180), 1, true),
                    BorderFactory.createEmptyBorder(4, 4, 4, 4)
            ));
            setPreferredSize(new Dimension(54, 62));
        }
    }

    // ── Section label ───────────────────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_MONO(10f));
        lbl.setForeground(Theme.TEXT_DIM);
        return lbl;
    }

    // ── Neon title label ────────────────────────────────────────────────────
    public static JLabel titleLabel(String text, float size, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(Theme.FONT_TITLE(size));
        lbl.setForeground(color);
        return lbl;
    }

    // ── Styled separator ────────────────────────────────────────────────────
    public static JSeparator neonSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0, 100, 160, 80));
        sep.setBackground(Theme.BG_PANEL);
        return sep;
    }

    // ── Dark scrollpane ─────────────────────────────────────────────────────
    public static JScrollPane darkScroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        return sp;
    }

    // ── Dark scrollbar UI ───────────────────────────────────────────────────
    static class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0, 150, 200, 100);
            trackColor = new Color(0, 0, 0, 0);
        }
        @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
        private JButton zeroButton() {
            JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
        }
    }

    // ── Helper: set opaque=false recursively ────────────────────────────────
    public static void makeTransparent(Container c) {
        if (c instanceof JComponent) ((JComponent) c).setOpaque(false);
        for (Component ch : c.getComponents())
            if (ch instanceof Container) makeTransparent((Container) ch);
    }
}
