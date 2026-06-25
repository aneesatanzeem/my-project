package arcadepro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuScreen extends JPanel {

    private final AppFrame app;
    private JLabel playerLabel;

    public MenuScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // ── Header ─────────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(32, 0, 24, 0));

        JLabel logo = UIComponents.titleLabel("ARCADE PRO", 40f, Theme.NEON_CYAN);
        logo.setAlignmentX(CENTER_ALIGNMENT);

        playerLabel = UIComponents.titleLabel("PLAYER: —", 12f, Theme.TEXT_DIM);
        playerLabel.setAlignmentX(CENTER_ALIGNMENT);
        playerLabel.setFont(Theme.FONT_MONO(12f));

        header.add(logo);
        header.add(Box.createVerticalStrut(6));
        header.add(playerLabel);

        // ── Grid of cards ─────────────────────────────────────────────────
        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(0, 40, 40, 40));

        grid.add(gameCard("TIC TAC TOE",  "Classic strategy", Theme.NEON_BLUE,   false, "TTT", "tictactoe"));
        grid.add(gameCard("AKINATOR",     "Neural guesser",   Theme.NEON_PINK,   false, "AKI", "akinator"));
        grid.add(gameCard("SNAKE",        "Chase the tail",   Theme.NEON_GREEN,  false, "SNK", "snake"));
        grid.add(gameCard("2048 PUZZLE",  "Number merge",     Theme.NEON_YELLOW, false, "PZL", "puzzle"));
        grid.add(gameCard("LEADERBOARD",  "Rankings & stats", Theme.NEON_PURPLE, false, "LB",  "leaderboard"));
        grid.add(gameCard("PROFILE",      "Manage account",   Theme.NEON_CYAN,   false, "PM",  "profile"));

        add(header, BorderLayout.NORTH);
        add(grid,   BorderLayout.CENTER);

        // ── Footer with Mute / Logout ─────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        UIComponents.NeonButton muteBtn = new UIComponents.NeonButton(
                AudioManager.get().isMuted() ? "♪ UNMUTE" : "♪ MUTE", Theme.NEON_PURPLE);
        muteBtn.addActionListener(e -> {
            AudioManager.get().setMuted(!AudioManager.get().isMuted());
            muteBtn.setText(AudioManager.get().isMuted() ? "♪ UNMUTE" : "♪ MUTE");
        });

        UIComponents.NeonButton logoutBtn = new UIComponents.NeonButton("⏻ LOGOUT", Theme.ERROR_RED);
        logoutBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(app,
                    "Log out of Arcade Pro?", "LOGOUT",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) app.logout();
        });

        footer.add(muteBtn);
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel gameCard(String title, String desc, Color accent,
                            boolean comingSoon, String action, String iconName) {
        UIComponents.GlowPanel card = new UIComponents.GlowPanel(accent, 10);
        card.setLayout(new BorderLayout());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

        // Icon (from resources/source/<iconName>.png — silent fallback if missing)
        ImageIcon icon = UIComponents.loadIcon(iconName, 48);
        if (icon != null) {
            JLabel iconLbl = new JLabel(icon);
            iconLbl.setAlignmentX(CENTER_ALIGNMENT);
            inner.add(Box.createVerticalStrut(4));
            inner.add(iconLbl);
            inner.add(Box.createVerticalStrut(10));
        } else {
            inner.add(Box.createVerticalGlue());
        }

        JLabel tLbl = new JLabel(title);
        tLbl.setFont(Theme.FONT_LABEL(13f));
        tLbl.setForeground(Theme.TEXT_PRIMARY);
        tLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel dLbl = new JLabel(desc);
        dLbl.setFont(Theme.FONT_BODY(12f));
        dLbl.setForeground(Theme.TEXT_DIM);
        dLbl.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(tLbl);
        inner.add(Box.createVerticalStrut(6));
        inner.add(dLbl);
        inner.add(Box.createVerticalGlue());

        if (comingSoon) {
            JLabel tag = new JLabel("COMING SOON");
            tag.setFont(Theme.FONT_MONO(9f));
            tag.setForeground(Theme.NEON_YELLOW);
            tag.setAlignmentX(CENTER_ALIGNMENT);
            inner.add(Box.createVerticalStrut(4));
            inner.add(tag);
        }

        card.add(inner, BorderLayout.CENTER);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.glowColor = accent.brighter();
                card.repaint();
            }
            public void mouseExited(MouseEvent e) {
                card.glowColor = accent;
                card.repaint();
            }
            public void mouseClicked(MouseEvent e) { handleCardClick(action, comingSoon); }
        });

        return card;
    }

    private void handleCardClick(String action, boolean comingSoon) {
        switch (action) {
            case "LB"  -> app.show(AppFrame.SCREEN_LEADERBOARD);
            case "PM"  -> app.show(AppFrame.SCREEN_PROFILE_MGMT);
            case "TTT" -> app.show(AppFrame.SCREEN_TICTACTOE);
            case "AKI" -> app.show(AppFrame.SCREEN_AKINATOR);
            case "PZL" -> app.show(AppFrame.SCREEN_PUZZLE);
            case "SNK" -> app.show(AppFrame.SCREEN_SNAKE);
            default -> {
                if (comingSoon) {
                    JOptionPane.showMessageDialog(app,
                            "<html><body style='font-family:Courier New; color:#00d2ff; background:#020818;'>" +
                            "<b>COMING SOON</b><br>This game will be added in a future build.</body></html>",
                            "ARCADE PRO", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
    }

    public void refresh() {
        DataManager.Profile u = app.getCurrentUser();
        if (u != null)
            playerLabel.setText("PLAYER: " + u.nick.toUpperCase());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(0, 200, 255, 7));
        for (int x = 0; x < getWidth(); x += 40)  g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
    }
}
