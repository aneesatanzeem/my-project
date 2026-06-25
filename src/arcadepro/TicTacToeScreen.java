package arcadepro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * Tic Tac Toe screen.
 * Modes:
 *   - Player vs Player (second player is a "guest" — only nickname required)
 *   - Player vs Computer (smart AI using minimax — wins or blocks optimally)
 *
 * Stats (wins/losses/draws) are persisted via DataManager.recordTTTResult
 * keyed by nickname. The logged-in user always plays as 'X'. The opponent
 * (guest or AI) plays as 'O'. Guest stats are saved under their nickname too.
 */
public class TicTacToeScreen extends JPanel {

    private final AppFrame app;

    // Game state
    private final char[] board = new char[9];   // ' ' empty, 'X' or 'O'
    private boolean      gameOver = false;
    private boolean      xTurn    = true;       // X always starts
    private boolean      aiMode   = false;      // true => PvAI, false => PvP

    // Players
    private String p1Name, p1Nick;   // logged-in user (X)
    private String p2Name, p2Nick;   // guest or "Computer" (O)

    // Session counters (this session only, on top of persisted totals)
    private int sessionWinsX = 0, sessionWinsO = 0, sessionDraws = 0;

    // UI
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     root       = new JPanel(cardLayout);

    private JPanel       boardPanel;
    private CellButton[] cells = new CellButton[9];
    private JLabel       statusLabel;
    private JLabel       scoreLabel;
    private JLabel       p1Label;
    private JLabel       p2Label;

    private static final String CARD_MODE = "MODE";
    private static final String CARD_GAME = "GAME";

    private static final int[][] WIN_LINES = {
            {0,1,2},{3,4,5},{6,7,8},
            {0,3,6},{1,4,7},{2,5,8},
            {0,4,8},{2,4,6}
    };

    public TicTacToeScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        root.setOpaque(false);
        root.add(buildModePanel(), CARD_MODE);
        root.add(buildGamePanel(), CARD_GAME);
        add(root, BorderLayout.CENTER);
    }

    /** Called by AppFrame whenever this screen is shown. */
    public void onEnter() {
        DataManager.Profile p = app.getCurrentUser();
        if (p == null) {
            app.show(AppFrame.SCREEN_MENU);
            return;
        }
        p1Name = p.name;
        p1Nick = p.nick;
        sessionWinsX = sessionWinsO = sessionDraws = 0;
        cardLayout.show(root, CARD_MODE);
    }

    // ─────────────────────────────────────────────────────────────────────
    // MODE SELECTION SCREEN
    // ─────────────────────────────────────────────────────────────────────
    private JPanel buildModePanel() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);

        // top bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(24, 30, 0, 30));
        JLabel title = UIComponents.titleLabel("TIC TAC TOE", 22f, Theme.NEON_BLUE);
        UIComponents.NeonButton back = new UIComponents.NeonButton("← MENU", Theme.NEON_BLUE);
        back.setPreferredSize(new Dimension(120, 36));
        back.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));
        top.add(title, BorderLayout.WEST);
        top.add(back,  BorderLayout.EAST);

        // center cards
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 2, 24, 24));
        cards.setOpaque(false);

        cards.add(modeCard("👥  PLAYER vs PLAYER",
                "Play with a friend on the same\nkeyboard. Guest joins as Player 2.",
                Theme.NEON_PINK, () -> openGuestDialog()));

        cards.add(modeCard("🤖  PLAYER vs COMPUTER",
                "Challenge a smart AI that uses\nminimax — it wins or blocks every time.",
                Theme.NEON_GREEN, () -> startGame(true, "Computer", "AI")));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(20, 40, 40, 40);
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = 1; gc.weighty = 0;
        center.add(cards, gc);

        wrap.add(top,    BorderLayout.NORTH);
        wrap.add(center, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel modeCard(String title, String desc, Color accent, Runnable onClick) {
        UIComponents.GlowPanel card = new UIComponents.GlowPanel(accent, 12);
        card.setLayout(new BorderLayout());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(260, 220));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(28, 22, 28, 22));

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_LABEL(15f));
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setAlignmentX(CENTER_ALIGNMENT);

        JTextArea d = new JTextArea(desc);
        d.setOpaque(false);
        d.setEditable(false);
        d.setFocusable(false);
        d.setForeground(Theme.TEXT_DIM);
        d.setFont(Theme.FONT_BODY(12f));
        d.setAlignmentX(CENTER_ALIGNMENT);
        d.setBorder(new EmptyBorder(12, 0, 0, 0));

        inner.add(Box.createVerticalGlue());
        inner.add(t);
        inner.add(d);
        inner.add(Box.createVerticalGlue());
        card.add(inner, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            @Override public void mouseEntered(MouseEvent e) { card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
        });
        return card;
    }

    private void openGuestDialog() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_PANEL);
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel l1 = new JLabel("Guest name:");
        JLabel l2 = new JLabel("Nickname:");
        l1.setForeground(Theme.TEXT_PRIMARY); l1.setFont(Theme.FONT_MONO(12f));
        l2.setForeground(Theme.TEXT_PRIMARY); l2.setFont(Theme.FONT_MONO(12f));

        UIComponents.NeonField nameF = new UIComponents.NeonField(14);
        UIComponents.NeonField nickF = new UIComponents.NeonField(14);
        nameF.setText("Guest");
        nickF.setText("guest");

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6); g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(l1, g);
        g.gridx = 1;              form.add(nameF, g);
        g.gridx = 0; g.gridy = 1; form.add(l2, g);
        g.gridx = 1;              form.add(nickF, g);

        int res = JOptionPane.showConfirmDialog(this, form, "Guest Player",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String n  = nameF.getText().trim();
            String nk = nickF.getText().trim();
            if (n.isEmpty())  n  = "Guest";
            if (nk.isEmpty()) nk = "guest";
            if (nk.equalsIgnoreCase(p1Nick)) nk = nk + "_2";
            startGame(false, n, nk);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // GAME SCREEN
    // ─────────────────────────────────────────────────────────────────────
    private JPanel buildGamePanel() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);

        // top bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(20, 30, 0, 30));
        JLabel title = UIComponents.titleLabel("TIC TAC TOE", 18f, Theme.NEON_BLUE);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        UIComponents.NeonButton newBtn  = new UIComponents.NeonButton("NEW ROUND", Theme.NEON_GREEN);
        UIComponents.NeonButton modeBtn = new UIComponents.NeonButton("CHANGE MODE", Theme.NEON_YELLOW);
        UIComponents.NeonButton menuBtn = new UIComponents.NeonButton("← MENU", Theme.NEON_BLUE);
        newBtn .setPreferredSize(new Dimension(130, 36));
        modeBtn.setPreferredSize(new Dimension(140, 36));
        menuBtn.setPreferredSize(new Dimension(110, 36));
        newBtn .addActionListener(e -> resetBoard(true));
        modeBtn.addActionListener(e -> cardLayout.show(root, CARD_MODE));
        menuBtn.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));
        rightBtns.add(newBtn); rightBtns.add(modeBtn); rightBtns.add(menuBtn);

        top.add(title,    BorderLayout.WEST);
        top.add(rightBtns,BorderLayout.EAST);

        // info row: players + status
        JPanel info = new JPanel(new GridLayout(1, 3, 12, 0));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(16, 30, 8, 30));

        p1Label = playerChip("X", Theme.NEON_CYAN);
        p2Label = playerChip("O", Theme.NEON_PINK);
        scoreLabel = new JLabel("0 - 0   draws: 0", SwingConstants.CENTER);
        scoreLabel.setFont(Theme.FONT_MONO(13f));
        scoreLabel.setForeground(Theme.TEXT_DIM);

        info.add(p1Label);
        info.add(scoreLabel);
        info.add(p2Label);

        // status
        statusLabel = new JLabel("YOUR TURN", SwingConstants.CENTER);
        statusLabel.setFont(Theme.FONT_LABEL(14f));
        statusLabel.setForeground(Theme.NEON_CYAN);
        statusLabel.setBorder(new EmptyBorder(4, 0, 8, 0));

        // board
        UIComponents.GlowPanel boardWrap = new UIComponents.GlowPanel(Theme.BORDER, 12);
        boardWrap.setLayout(new GridBagLayout());

        boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        boardPanel.setOpaque(false);
        boardPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        boardPanel.setPreferredSize(new Dimension(360, 360));
        for (int i = 0; i < 9; i++) {
            final int idx = i;
            CellButton b = new CellButton();
            b.addActionListener(e -> handleClick(idx));
            cells[i] = b;
            boardPanel.add(b);
        }
        boardWrap.add(boardPanel);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 30, 24, 30));
        center.add(statusLabel, BorderLayout.NORTH);
        center.add(boardWrap,   BorderLayout.CENTER);

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.add(top);
        north.add(info);

        wrap.add(north,  BorderLayout.NORTH);
        wrap.add(center, BorderLayout.CENTER);
        return wrap;
    }

    private JLabel playerChip(String mark, Color c) {
        JLabel l = new JLabel(mark, SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(Theme.BG_PANEL);
        l.setForeground(c);
        l.setFont(Theme.FONT_LABEL(13f));
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(c, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        return l;
    }

    private void startGame(boolean ai, String oppName, String oppNick) {
        this.aiMode = ai;
        this.p2Name = oppName;
        this.p2Nick = oppNick;
        p1Label.setText("<html><center>" + escape(p1Nick) + "<br><span style='color:#5AAFFF;'>X — YOU</span></center></html>");
        p2Label.setText("<html><center>" + escape(p2Nick) +
                "<br><span style='color:#FF6FA8;'>" + (ai ? "O — AI" : "O — GUEST") + "</span></center></html>");
        resetBoard(true);
        cardLayout.show(root, CARD_GAME);
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("<","&lt;").replace(">","&gt;");
    }

    private void resetBoard(boolean xStarts) {
        for (int i = 0; i < 9; i++) { board[i] = ' '; cells[i].setMark(' ', false); cells[i].setEnabled(true); }
        gameOver = false;
        xTurn = xStarts;
        updateStatus();
        if (aiMode && !xTurn) {
            // (X always starts here, so this branch is for completeness)
            SwingUtilities.invokeLater(this::aiMove);
        }
    }

    private void handleClick(int idx) {
        if (gameOver || board[idx] != ' ') return;
        // In AI mode, only allow human moves on X's turn
        if (aiMode && !xTurn) return;

        place(idx, xTurn ? 'X' : 'O');
        if (checkEndAndMaybeFinish()) return;

        xTurn = !xTurn;
        updateStatus();

        if (aiMode && !xTurn && !gameOver) {
            // schedule AI move with tiny delay so UI updates
            Timer t = new Timer(280, e -> aiMove());
            t.setRepeats(false);
            t.start();
        }
    }

    private void place(int idx, char mark) {
        board[idx] = mark;
        cells[idx].setMark(mark, false);
    }

    private void aiMove() {
        if (gameOver) return;
        int move = bestMove();
        if (move >= 0) {
            place(move, 'O');
            if (checkEndAndMaybeFinish()) return;
            xTurn = true;
            updateStatus();
        }
    }

    // ── Minimax AI ─────────────────────────────────────────
    private int bestMove() {
        // Quick optimal opening for empty board (corner)
        boolean empty = true;
        for (char c : board) if (c != ' ') { empty = false; break; }
        if (empty) return new Random().nextInt(2) == 0 ? 0 : 4;

        int bestScore = Integer.MIN_VALUE;
        int bestIdx = -1;
        for (int i = 0; i < 9; i++) {
            if (board[i] == ' ') {
                board[i] = 'O';
                int score = minimax(false, 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
                board[i] = ' ';
                if (score > bestScore) { bestScore = score; bestIdx = i; }
            }
        }
        return bestIdx;
    }

    private int minimax(boolean maximizing, int depth, int alpha, int beta) {
        char w = winner();
        if (w == 'O') return 10 - depth;
        if (w == 'X') return depth - 10;
        if (isFull()) return 0;

        if (maximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = 'O';
                    int v = minimax(false, depth + 1, alpha, beta);
                    board[i] = ' ';
                    best = Math.max(best, v);
                    alpha = Math.max(alpha, v);
                    if (beta <= alpha) break;
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = 'X';
                    int v = minimax(true, depth + 1, alpha, beta);
                    board[i] = ' ';
                    best = Math.min(best, v);
                    beta = Math.min(beta, v);
                    if (beta <= alpha) break;
                }
            }
            return best;
        }
    }

    // ── Win detection ─────────────────────────────────────
    private char winner() {
        for (int[] L : WIN_LINES) {
            if (board[L[0]] != ' ' && board[L[0]] == board[L[1]] && board[L[1]] == board[L[2]])
                return board[L[0]];
        }
        return ' ';
    }

    private int[] winningLine() {
        for (int[] L : WIN_LINES) {
            if (board[L[0]] != ' ' && board[L[0]] == board[L[1]] && board[L[1]] == board[L[2]])
                return L;
        }
        return null;
    }

    private boolean isFull() {
        for (char c : board) if (c == ' ') return false;
        return true;
    }

    private boolean checkEndAndMaybeFinish() {
        char w = winner();
        if (w != ' ') {
            int[] line = winningLine();
            if (line != null) for (int i : line) cells[i].setMark(w, true);
            for (int i = 0; i < 9; i++) cells[i].setEnabled(false);
            gameOver = true;

            if (w == 'X') {
                sessionWinsX++;
                statusLabel.setText(p1Nick.toUpperCase() + " WINS!");
                statusLabel.setForeground(Theme.SUCCESS_GRN);
                DataManager.recordTTTResult(p1Name, p1Nick, "win");
                if (!aiMode) DataManager.recordTTTResult(p2Name, p2Nick, "loss");
                else        DataManager.recordTTTResult(p2Name, p2Nick, "loss"); // also track AI losses
                AudioManager.get().playWin();
            } else {
                sessionWinsO++;
                statusLabel.setText(p2Nick.toUpperCase() + (aiMode ? " (AI) WINS!" : " WINS!"));
                statusLabel.setForeground(Theme.NEON_PINK);
                DataManager.recordTTTResult(p1Name, p1Nick, "loss");
                DataManager.recordTTTResult(p2Name, p2Nick, "win");
                AudioManager.get().playLose();
            }
            updateScore();
            return true;
        }
        if (isFull()) {
            gameOver = true;
            sessionDraws++;
            statusLabel.setText("DRAW!");
            statusLabel.setForeground(Theme.NEON_YELLOW);
            DataManager.recordTTTResult(p1Name, p1Nick, "draw");
            DataManager.recordTTTResult(p2Name, p2Nick, "draw");
            updateScore();
            return true;
        }
        return false;
    }

    private void updateStatus() {
        if (gameOver) return;
        if (xTurn) {
            statusLabel.setText(p1Nick.toUpperCase() + "'S TURN  (X)");
            statusLabel.setForeground(Theme.NEON_CYAN);
        } else {
            statusLabel.setText((aiMode ? "AI THINKING..." : p2Nick.toUpperCase() + "'S TURN  (O)"));
            statusLabel.setForeground(Theme.NEON_PINK);
        }
    }

    private void updateScore() {
        scoreLabel.setText(sessionWinsX + " - " + sessionWinsO + "   draws: " + sessionDraws);
    }

    // ── Cell button ───────────────────────────────────────
    static class CellButton extends JButton {
        private char mark = ' ';
        private boolean winning = false;

        CellButton() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Theme.FONT_TITLE(64f));
        }

        void setMark(char m, boolean win) {
            this.mark = m;
            this.winning = win;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // background
            Color bg = winning ? new Color(0, 60, 90) : new Color(0, 25, 60);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            // border
            Color bd = winning ? Theme.NEON_GREEN : new Color(0, 100, 160);
            g2.setColor(bd);
            g2.setStroke(new BasicStroke(winning ? 2.4f : 1.2f));
            g2.drawRoundRect(1, 1, w - 2, h - 2, 14, 14);

            if (mark != ' ') {
                Color c = mark == 'X' ? Theme.NEON_CYAN : Theme.NEON_PINK;
                if (winning) c = Theme.NEON_GREEN;
                g2.setColor(c);
                int pad = Math.min(w, h) / 5;
                g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (mark == 'X') {
                    g2.drawLine(pad, pad, w - pad, h - pad);
                    g2.drawLine(w - pad, pad, pad, h - pad);
                } else {
                    g2.drawOval(pad, pad, w - 2 * pad, h - 2 * pad);
                }
            }
            g2.dispose();
        }
    }

    // background grid (consistent with other screens)
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(0, 200, 255, 7));
        for (int x = 0; x < getWidth(); x += 40)  g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
    }
}
