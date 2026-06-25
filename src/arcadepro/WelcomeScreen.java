package arcadepro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class WelcomeScreen extends JPanel {

    private final AppFrame app;
    private JProgressBar  progressBar;
    private JLabel        moduleLabel;
    private JLabel        percentLabel;
    private Timer         timer;
    private int           progress = 0;

    private static final String[] MODULES = {
        "LOADING KERNEL...",
        "INIT GRAPHICS ENGINE...",
        "LOADING GAME ASSETS...",
        "CALIBRATING AI MODULE...",
        "CONNECTING PROFILE DATABASE...",
        "SYSTEM READY."
    };

    public WelcomeScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setMaximumSize(new Dimension(500, 400));

        // Big title
        JLabel title = new JLabel("ARCADE PRO");
        title.setFont(Theme.FONT_TITLE(56f));
        title.setForeground(Theme.NEON_CYAN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("SEMESTER PROJECT EDITION");
        sub.setFont(Theme.FONT_MONO(12f));
        sub.setForeground(Theme.TEXT_DIM);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        // Progress container
        JPanel progPanel = new JPanel(new BorderLayout(0, 6));
        progPanel.setOpaque(false);
        progPanel.setMaximumSize(new Dimension(420, 70));
        progPanel.setAlignmentX(CENTER_ALIGNMENT);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel initLbl = new JLabel("INITIALIZING SYSTEMS");
        initLbl.setFont(Theme.FONT_MONO(10f));
        initLbl.setForeground(Theme.TEXT_DIM);
        percentLabel = new JLabel("0%");
        percentLabel.setFont(Theme.FONT_MONO(10f));
        percentLabel.setForeground(Theme.NEON_CYAN);
        topRow.add(initLbl, BorderLayout.WEST);
        topRow.add(percentLabel, BorderLayout.EAST);

        progressBar = new JProgressBar(0, 100);
        progressBar.setForeground(Theme.NEON_CYAN);
        progressBar.setBackground(new Color(0, 40, 80));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(420, 8));
        progressBar.setStringPainted(false);
        // Custom UI for rounded bar
        progressBar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth(), h = c.getHeight();
                g2.setColor(new Color(0, 40, 80));
                g2.fillRoundRect(0, 0, w, h, h, h);
                int filled = (int) (w * (progressBar.getValue() / 100.0));
                if (filled > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(0, 80, 255),
                            filled, 0, Theme.NEON_CYAN);
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, filled, h, h, h);
                }
            }
        });

        moduleLabel = new JLabel("▶ " + MODULES[0]);
        moduleLabel.setFont(Theme.FONT_MONO(11f));
        moduleLabel.setForeground(Theme.TEXT_DIM);
        moduleLabel.setAlignmentX(CENTER_ALIGNMENT);

        progPanel.add(topRow, BorderLayout.NORTH);
        progPanel.add(progressBar, BorderLayout.CENTER);
        progPanel.add(moduleLabel, BorderLayout.SOUTH);

        center.add(title);
        center.add(Box.createVerticalStrut(6));
        center.add(sub);
        center.add(Box.createVerticalStrut(60));
        center.add(progPanel);

        add(center);
    }

    /** Kick off the loading animation (called by AppFrame each time screen is shown). */
    public void startLoader() {
        progress = 0;
        progressBar.setValue(0);
        percentLabel.setText("0%");
        moduleLabel.setText("▶ " + MODULES[0]);

        if (timer != null && timer.isRunning()) timer.stop();

        timer = new Timer(30, (ActionEvent e) -> {
            progress += (int) (Math.random() * 4) + 1;
            if (progress > 100) progress = 100;

            progressBar.setValue(progress);
            percentLabel.setText(progress + "%");

            int mIdx = Math.min((progress * (MODULES.length - 1)) / 100, MODULES.length - 1);
            moduleLabel.setText("▶ " + MODULES[mIdx]);

            if (progress >= 100) {
                ((Timer) e.getSource()).stop();
                Timer delay = new Timer(600, ev -> app.show(AppFrame.SCREEN_PROFILE));
                delay.setRepeats(false);
                delay.start();
            }
        });
        timer.start();
    }

    // Grid background
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(0, 200, 255, 8));
        g2.setStroke(new BasicStroke(1f));
        for (int x = 0; x < getWidth(); x += 40)  g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
    }
}
