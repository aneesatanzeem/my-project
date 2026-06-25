package arcadepro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ProfileMgmtScreen extends JPanel {

    private final AppFrame app;
    private CardLayout cards;
    private JPanel     cardHost;

    // PIN verify
    private UIComponents.PinDigit[] vPin = new UIComponents.PinDigit[4];
    private JLabel verifyError;

    // Mgmt panel
    private JLabel infoName;
    private JLabel infoNick;
    private UIComponents.NeonField newNameField;
    private UIComponents.NeonField newNickField;
    private UIComponents.PinDigit[] newPin = new UIComponents.PinDigit[4];
    private JLabel statusMsg;

    public ProfileMgmtScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        cards    = new CardLayout();
        cardHost = new JPanel(cards);
        cardHost.setOpaque(false);
        cardHost.add(buildVerifyPanel(), "VERIFY");
        cardHost.add(buildMgmtPanel(),  "MGMT");
        add(cardHost);
    }

    // ── PIN Verify Panel ────────────────────────────────────────────────────
    private JPanel buildVerifyPanel() {
        UIComponents.GlowPanel panel = new UIComponents.GlowPanel(Theme.NEON_CYAN, 8);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(380, 320));
        panel.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JLabel title = UIComponents.titleLabel("VERIFY IDENTITY", 16f, Theme.NEON_CYAN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel msg = new JLabel("Enter your PIN to access profile settings");
        msg.setFont(Theme.FONT_BODY(12f));
        msg.setForeground(Theme.TEXT_DIM);
        msg.setAlignmentX(CENTER_ALIGNMENT);

        JLabel pinLbl = UIComponents.sectionLabel("4-DIGIT PIN");
        pinLbl.setAlignmentX(LEFT_ALIGNMENT);

        JPanel pinRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pinRow.setOpaque(false);
        pinRow.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < 4; i++) { vPin[i] = new UIComponents.PinDigit(); pinRow.add(vPin[i]); }

        verifyError = new JLabel(" ");
        verifyError.setFont(Theme.FONT_MONO(10f));
        verifyError.setForeground(Theme.ERROR_RED);
        verifyError.setAlignmentX(LEFT_ALIGNMENT);

        UIComponents.NeonButton verifyBtn = new UIComponents.NeonButton("VERIFY PIN", Theme.NEON_BLUE);
        verifyBtn.setAlignmentX(LEFT_ALIGNMENT);
        verifyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        verifyBtn.addActionListener(e -> doVerify());

        UIComponents.NeonButton cancelBtn = new UIComponents.NeonButton("← CANCEL", new Color(60,60,100));
        cancelBtn.setAlignmentX(LEFT_ALIGNMENT);
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cancelBtn.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));

        setupPinNav(vPin, verifyBtn);

        panel.add(title);
        panel.add(Box.createVerticalStrut(16));
        panel.add(msg);
        panel.add(Box.createVerticalStrut(24));
        panel.add(pinLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(pinRow);
        panel.add(Box.createVerticalStrut(6));
        panel.add(verifyError);
        panel.add(Box.createVerticalStrut(16));
        panel.add(verifyBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(cancelBtn);

        return panel;
    }

    // ── Management Panel ────────────────────────────────────────────────────
    private JPanel buildMgmtPanel() {
        UIComponents.GlowPanel panel = new UIComponents.GlowPanel(Theme.NEON_CYAN, 8);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(430, 560));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        JLabel title = UIComponents.titleLabel("PROFILE MANAGEMENT", 15f, Theme.NEON_CYAN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        // Info rows
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 8));
        infoPanel.setOpaque(false);
        infoPanel.setAlignmentX(LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel nL = UIComponents.sectionLabel("NAME");
        infoName   = new JLabel("—");
        infoName.setFont(Theme.FONT_MONO(12f));
        infoName.setForeground(Theme.NEON_CYAN);

        JLabel nkL = UIComponents.sectionLabel("NICKNAME");
        infoNick    = new JLabel("—");
        infoNick.setFont(Theme.FONT_MONO(12f));
        infoNick.setForeground(Theme.NEON_CYAN);

        infoPanel.add(nL); infoPanel.add(nkL);
        infoPanel.add(infoName); infoPanel.add(infoNick);

        JSeparator sep1 = UIComponents.neonSeparator();
        sep1.setAlignmentX(LEFT_ALIGNMENT);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

        // Change name / nick
        JLabel changeLbl = UIComponents.sectionLabel("CHANGE NAME / NICKNAME");
        changeLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nnL = UIComponents.sectionLabel("NEW NAME  (blank = keep)");
        nnL.setAlignmentX(LEFT_ALIGNMENT);
        newNameField = new UIComponents.NeonField(20);
        newNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        newNameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nkLbl = UIComponents.sectionLabel("NEW NICKNAME  (blank = keep)");
        nkLbl.setAlignmentX(LEFT_ALIGNMENT);
        newNickField = new UIComponents.NeonField(20);
        newNickField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        newNickField.setAlignmentX(LEFT_ALIGNMENT);

        UIComponents.NeonButton saveNameBtn = new UIComponents.NeonButton("SAVE NAME / NICKNAME", Theme.NEON_BLUE);
        saveNameBtn.setAlignmentX(LEFT_ALIGNMENT);
        saveNameBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveNameBtn.addActionListener(e -> saveNameNick());

        JSeparator sep2 = UIComponents.neonSeparator();
        sep2.setAlignmentX(LEFT_ALIGNMENT);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

        // Change PIN
        JLabel pinLbl2 = UIComponents.sectionLabel("NEW 4-DIGIT PIN");
        pinLbl2.setAlignmentX(LEFT_ALIGNMENT);
        JPanel pinRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pinRow.setOpaque(false);
        pinRow.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < 4; i++) { newPin[i] = new UIComponents.PinDigit(); pinRow.add(newPin[i]); }

        UIComponents.NeonButton savePinBtn = new UIComponents.NeonButton("CHANGE PIN", Theme.NEON_BLUE);
        savePinBtn.setAlignmentX(LEFT_ALIGNMENT);
        savePinBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        savePinBtn.addActionListener(e -> savePin());
        setupPinNav(newPin, savePinBtn);

        // Status
        statusMsg = new JLabel(" ");
        statusMsg.setFont(Theme.FONT_MONO(10f));
        statusMsg.setForeground(Theme.SUCCESS_GRN);
        statusMsg.setAlignmentX(LEFT_ALIGNMENT);

        JSeparator sep3 = UIComponents.neonSeparator();
        sep3.setAlignmentX(LEFT_ALIGNMENT);
        sep3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

        // Bottom row
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        UIComponents.NeonButton backBtn   = new UIComponents.NeonButton("← MENU",         new Color(40,60,120));
        UIComponents.NeonButton deleteBtn = new UIComponents.NeonButton("DELETE PROFILE",  new Color(160, 0, 40));
        backBtn.addActionListener(e  -> app.show(AppFrame.SCREEN_MENU));
        deleteBtn.addActionListener(e -> confirmDelete());
        btnRow.add(backBtn); btnRow.add(deleteBtn);

        // Assemble
        panel.add(title);
        panel.add(Box.createVerticalStrut(16));
        panel.add(infoPanel);
        panel.add(Box.createVerticalStrut(14));
        panel.add(sep1);
        panel.add(Box.createVerticalStrut(12));
        panel.add(changeLbl);
        panel.add(Box.createVerticalStrut(8));
        panel.add(nnL);
        panel.add(Box.createVerticalStrut(4));
        panel.add(newNameField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(nkLbl);
        panel.add(Box.createVerticalStrut(4));
        panel.add(newNickField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(saveNameBtn);
        panel.add(Box.createVerticalStrut(12));
        panel.add(sep2);
        panel.add(Box.createVerticalStrut(12));
        panel.add(pinLbl2);
        panel.add(Box.createVerticalStrut(6));
        panel.add(pinRow);
        panel.add(Box.createVerticalStrut(8));
        panel.add(savePinBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(statusMsg);
        panel.add(Box.createVerticalStrut(12));
        panel.add(sep3);
        panel.add(Box.createVerticalStrut(14));
        panel.add(btnRow);

        return panel;
    }

    // ── Actions ─────────────────────────────────────────────────────────────
    private void doVerify() {
        String pin = getPin(vPin);
        if (pin.length() < 4) { verifyError.setText("ENTER ALL 4 PIN DIGITS"); return; }
        DataManager.Profile u = app.getCurrentUser();
        if (!u.pin.equals(pin)) { verifyError.setText("INCORRECT PIN"); clearPin(vPin); return; }

        verifyError.setText(" ");
        infoName.setText(u.name);
        infoNick.setText(u.nick);
        newNameField.setText("");
        newNickField.setText("");
        clearPin(newPin);
        statusMsg.setText(" ");
        cards.show(cardHost, "MGMT");
    }

    private void saveNameNick() {
        String name = newNameField.getText().trim();
        String nick = newNickField.getText().trim();
        DataManager.Profile u = app.getCurrentUser();

        if (name.isEmpty() && nick.isEmpty()) {
            setStatus("ENTER A NEW NAME OR NICKNAME", false); return;
        }
        if (!name.isEmpty() && !name.equalsIgnoreCase(u.name) && DataManager.findProfile(name) != null) {
            setStatus("USERNAME ALREADY TAKEN", false); return;
        }

        String oldName = u.name;
        if (!name.isEmpty()) u.name = name;
        if (!nick.isEmpty()) u.nick = nick;

        if (!name.isEmpty() && !name.equalsIgnoreCase(oldName)) {
            DataManager.renameProfile(oldName, u);
        } else {
            DataManager.addOrUpdateProfile(u);
        }

        infoName.setText(u.name);
        infoNick.setText(u.nick);
        setStatus("PROFILE UPDATED SUCCESSFULLY", true);
    }

    private void savePin() {
        String pin = getPin(newPin);
        if (pin.length() < 4) { setStatus("ENTER ALL 4 DIGITS FOR NEW PIN", false); return; }
        DataManager.Profile u = app.getCurrentUser();
        u.pin = pin;
        DataManager.addOrUpdateProfile(u);
        clearPin(newPin);
        setStatus("PIN CHANGED SUCCESSFULLY", true);
    }

    private void confirmDelete() {
        int choice = JOptionPane.showConfirmDialog(app,
                "Delete your profile permanently? This cannot be undone.",
                "CONFIRM DELETE", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            DataManager.deleteProfile(app.getCurrentUser().name);
            app.logout();
        }
    }

    private void setStatus(String msg, boolean ok) {
        statusMsg.setForeground(ok ? Theme.SUCCESS_GRN : Theme.ERROR_RED);
        statusMsg.setText(msg);
        Timer t = new Timer(3000, e -> statusMsg.setText(" "));
        t.setRepeats(false);
        t.start();
    }

    // ── Called by AppFrame on entry ─────────────────────────────────────────
    public void showPinVerify() {
        clearPin(vPin);
        verifyError.setText(" ");
        cards.show(cardHost, "VERIFY");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private String getPin(UIComponents.PinDigit[] d) {
        StringBuilder sb = new StringBuilder();
        for (UIComponents.PinDigit digit : d) sb.append(new String(digit.getPassword()));
        return sb.toString();
    }

    private void clearPin(UIComponents.PinDigit[] d) {
        for (UIComponents.PinDigit digit : d) digit.setText("");
        if (d.length > 0) d[0].requestFocus();
    }

    private void setupPinNav(UIComponents.PinDigit[] digits, JButton btn) {
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            digits[i].addKeyListener(new KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    String txt = new String(digits[idx].getPassword());
                    if (!txt.isEmpty() && !Character.isDigit(txt.charAt(0))) { digits[idx].setText(""); return; }
                    if (!txt.isEmpty() && idx < 3) digits[idx + 1].requestFocus();
                    if (txt.isEmpty() && idx > 0 && e.getKeyCode() == KeyEvent.VK_BACK_SPACE)
                        digits[idx - 1].requestFocus();
                    if (idx == 3 && !txt.isEmpty()) btn.doClick();
                }
            });
        }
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
