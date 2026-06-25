package arcadepro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ProfileScreen extends JPanel {

    private final AppFrame app;
    private CardLayout cards;
    private JPanel     cardHost;

    // Login widgets
    private UIComponents.NeonField loginNameField;
    private UIComponents.PinDigit[] loginPin = new UIComponents.PinDigit[4];
    private JLabel loginError;

    // Register widgets
    private UIComponents.NeonField regNameField;
    private UIComponents.NeonField regNickField;
    private UIComponents.PinDigit[] regPin = new UIComponents.PinDigit[4];
    private JLabel regError;

    public ProfileScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        cards    = new CardLayout();
        cardHost = new JPanel(cards);
        cardHost.setOpaque(false);
        cardHost.add(buildLoginPanel(),    "LOGIN");
        cardHost.add(buildRegisterPanel(), "REGISTER");
        add(cardHost);
    }

    // ── Login Panel ──────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        UIComponents.GlowPanel panel = new UIComponents.GlowPanel(Theme.NEON_CYAN, 8);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(400, 400));
        panel.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JLabel title = UIComponents.titleLabel("PROFILE ACCESS", 16f, Theme.NEON_CYAN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        // Name
        JLabel nameLbl = UIComponents.sectionLabel("USERNAME");
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        loginNameField = new UIComponents.NeonField(20);
        loginNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        loginNameField.setAlignmentX(LEFT_ALIGNMENT);

        // PIN
        JLabel pinLbl = UIComponents.sectionLabel("4-DIGIT PIN");
        pinLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPanel pinRow = buildPinRow(loginPin, "lpin");
        pinRow.setAlignmentX(LEFT_ALIGNMENT);

        // Error
        loginError = new JLabel(" ");
        loginError.setFont(Theme.FONT_MONO(10f));
        loginError.setForeground(Theme.ERROR_RED);
        loginError.setAlignmentX(LEFT_ALIGNMENT);

        // Buttons
        UIComponents.NeonButton loginBtn = new UIComponents.NeonButton("ACCESS SYSTEM", Theme.NEON_BLUE);
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> handleLogin());

        JLabel toggle = new JLabel("<html>New player? <font color='#00d2ff'><u>Create Profile →</u></font></html>");
        toggle.setFont(Theme.FONT_BODY(12f));
        toggle.setAlignmentX(CENTER_ALIGNMENT);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cards.show(cardHost, "REGISTER"); }
        });

        // Enter key on fields
        ActionListener loginAction = e -> handleLogin();
        loginNameField.addActionListener(loginAction);
        setupPinNav(loginPin, loginBtn);

        panel.add(title);
        panel.add(Box.createVerticalStrut(28));
        panel.add(nameLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(loginNameField);
        panel.add(Box.createVerticalStrut(16));
        panel.add(pinLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(pinRow);
        panel.add(Box.createVerticalStrut(8));
        panel.add(loginError);
        panel.add(Box.createVerticalStrut(14));
        panel.add(loginBtn);
        panel.add(Box.createVerticalStrut(16));
        panel.add(toggle);

        return panel;
    }

    // ── Register Panel ───────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        UIComponents.GlowPanel panel = new UIComponents.GlowPanel(Theme.NEON_CYAN, 8);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(400, 460));
        panel.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JLabel title = UIComponents.titleLabel("CREATE PROFILE", 16f, Theme.NEON_CYAN);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel nLbl  = UIComponents.sectionLabel("FULL NAME");
        nLbl.setAlignmentX(LEFT_ALIGNMENT);
        regNameField = new UIComponents.NeonField(20);
        regNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regNameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nnLbl = UIComponents.sectionLabel("NICKNAME / GAMERTAG");
        nnLbl.setAlignmentX(LEFT_ALIGNMENT);
        regNickField = new UIComponents.NeonField(20);
        regNickField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regNickField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel pinLbl = UIComponents.sectionLabel("SET 4-DIGIT PIN");
        pinLbl.setAlignmentX(LEFT_ALIGNMENT);
        JPanel pinRow = buildPinRow(regPin, "rpin");
        pinRow.setAlignmentX(LEFT_ALIGNMENT);

        regError = new JLabel(" ");
        regError.setFont(Theme.FONT_MONO(10f));
        regError.setForeground(Theme.ERROR_RED);
        regError.setAlignmentX(LEFT_ALIGNMENT);

        UIComponents.NeonButton regBtn = new UIComponents.NeonButton("CREATE PROFILE", Theme.NEON_BLUE);
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        regBtn.addActionListener(e -> handleRegister());
        setupPinNav(regPin, regBtn);

        JLabel toggle = new JLabel("<html>Already registered? <font color='#00d2ff'><u>Login →</u></font></html>");
        toggle.setFont(Theme.FONT_BODY(12f));
        toggle.setAlignmentX(CENTER_ALIGNMENT);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { cards.show(cardHost, "LOGIN"); }
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(22));
        panel.add(nLbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(regNameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(nnLbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(regNickField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(pinLbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(pinRow);
        panel.add(Box.createVerticalStrut(6));
        panel.add(regError);
        panel.add(Box.createVerticalStrut(12));
        panel.add(regBtn);
        panel.add(Box.createVerticalStrut(14));
        panel.add(toggle);

        return panel;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private JPanel buildPinRow(UIComponents.PinDigit[] digits, String id) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            digits[i] = new UIComponents.PinDigit();
            row.add(digits[i]);
        }
        return row;
    }

    private void setupPinNav(UIComponents.PinDigit[] digits, JButton actionBtn) {
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            digits[i].addKeyListener(new KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    String txt = new String(digits[idx].getPassword());
                    // Only keep digit
                    if (!txt.isEmpty() && !Character.isDigit(txt.charAt(0))) {
                        digits[idx].setText("");
                        return;
                    }
                    if (!txt.isEmpty() && idx < 3) digits[idx + 1].requestFocus();
                    if (txt.isEmpty() && idx > 0 && e.getKeyCode() == KeyEvent.VK_BACK_SPACE)
                        digits[idx - 1].requestFocus();
                    if (idx == 3 && !txt.isEmpty()) actionBtn.doClick();
                }
            });
        }
    }

    private String getPin(UIComponents.PinDigit[] digits) {
        StringBuilder sb = new StringBuilder();
        for (UIComponents.PinDigit d : digits) sb.append(new String(d.getPassword()));
        return sb.toString();
    }

    private void clearPin(UIComponents.PinDigit[] digits) {
        for (UIComponents.PinDigit d : digits) d.setText("");
        digits[0].requestFocus();
    }

    private void handleLogin() {
        String name = loginNameField.getText().trim();
        String pin  = getPin(loginPin);

        if (name.isEmpty())    { loginError.setText("USERNAME IS REQUIRED"); return; }
        if (pin.length() < 4)  { loginError.setText("ENTER ALL 4 PIN DIGITS"); return; }

        DataManager.Profile p = DataManager.findProfile(name);
        if (p == null)         { loginError.setText("PROFILE NOT FOUND"); return; }
        if (!p.pin.equals(pin)){ loginError.setText("INCORRECT PIN — ACCESS DENIED"); clearPin(loginPin); return; }

        loginError.setText(" ");
        app.loginSuccess(p);
    }

    private void handleRegister() {
        String name = regNameField.getText().trim();
        String nick = regNickField.getText().trim();
        String pin  = getPin(regPin);

        if (name.isEmpty()) { regError.setText("NAME IS REQUIRED"); return; }
        if (nick.isEmpty()) { regError.setText("NICKNAME IS REQUIRED"); return; }
        if (pin.length()<4) { regError.setText("ENTER ALL 4 PIN DIGITS"); return; }
        if (DataManager.findProfile(name) != null) { regError.setText("USERNAME ALREADY EXISTS"); return; }

        DataManager.Profile p = new DataManager.Profile(name, nick, pin);
        DataManager.addOrUpdateProfile(p);
        regError.setText(" ");
        app.loginSuccess(p);
    }

    public void reset() {
        loginNameField.setText("");
        regNameField.setText("");
        regNickField.setText("");
        loginError.setText(" ");
        regError.setText(" ");
        clearPin(loginPin);
        clearPin(regPin);
        cards.show(cardHost, "LOGIN");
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
