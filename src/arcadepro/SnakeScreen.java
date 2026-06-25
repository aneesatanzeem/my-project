package arcadepro;

import arcade.snake.SnakeGame;
import arcade.snake.SnakeQueue;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Snake game integrated as a CardLayout screen inside ArcadePro.
 * UI follows the neon Arcade-Pro theme. Logic is delegated to
 * {@link arcade.snake.SnakeGame} (queue-based snake from Ooplab project).
 *
 * Controls: Arrow keys or WASD. R = restart. Esc / ← MENU = exit.
 * Score is saved to the per-game leaderboard ("snake") via {@link DataManager}.
 */
public class SnakeScreen extends JPanel {

    /** Baseline cell size used only for the preferred size hint.
     *  Actual rendering cell size is computed dynamically from the
     *  available panel area so the board scales with the window. */
    private static final int BASE_CELL = 32;

    private final AppFrame app;
    private SnakeGame game;
    private Timer     timer;
    private boolean   started = false;
    private boolean   finished = false;

    private BoardPanel board;
    private JLabel scoreLbl, bestLbl, lengthLbl;

    public SnakeScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
        installKeys();
    }

    public void onEnter() {
        DataManager.Profile p = app.getCurrentUser();
        if (p == null) { app.show(AppFrame.SCREEN_MENU); return; }
        bestLbl.setText("BEST  " + DataManager.getSnakeBest(p.nick));
        newGame();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    // ── UI ───────────────────────────────────────────────────────────────
    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 24, 8, 24));
        header.add(UIComponents.titleLabel("~  SNAKE", 28f, Theme.NEON_GREEN), BorderLayout.WEST);

        UIComponents.NeonButton menuBtn = new UIComponents.NeonButton("← MENU", Theme.NEON_BLUE);
        menuBtn.addActionListener(e -> exitToMenu());
        header.add(menuBtn, BorderLayout.EAST);

        // Stats
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 24, 12, 24));
        scoreLbl  = statBox("SCORE 0",   Theme.NEON_CYAN);
        bestLbl   = statBox("BEST  0",   Theme.NEON_PINK);
        lengthLbl = statBox("LENGTH 3",  Theme.NEON_YELLOW);
        stats.add(scoreLbl); stats.add(bestLbl); stats.add(lengthLbl);

        // Board (centered, scales with available space)
        board = new BoardPanel();
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(8, 24, 8, 24));
        wrap.add(board);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 14));
        footer.setOpaque(false);
        UIComponents.NeonButton startBtn = new UIComponents.NeonButton("START", Theme.NEON_GREEN);
        startBtn.addActionListener(e -> { newGame(); requestFocusInWindow(); });
        UIComponents.NeonButton howBtn = new UIComponents.NeonButton("HOW TO PLAY", Theme.NEON_PURPLE);
        howBtn.addActionListener(e -> showHelp());
        footer.add(startBtn); footer.add(howBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(stats,  BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(wrap,  BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel statBox(String text, Color accent) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(Theme.FONT_LABEL(13f));
        l.setForeground(accent);
        l.setOpaque(true);
        l.setBackground(Theme.BG_PANEL);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent.darker(), 1),
                new EmptyBorder(10, 12, 10, 12)));
        return l;
    }

    private void showHelp() {
        HelpDialog.show(app, "~  SNAKE — HOW TO PLAY", Theme.NEON_GREEN, new String[][]{
            {"MOVE",    "Arrow keys or W A S D"},
            {"GOAL",    "Eat the red food to grow"},
            {"SPEED",   "Snake speeds up as you grow"},
            {"RESTART", "Press R or click START"},
            {"EXIT",    "Press Esc or ← MENU"},
            {"DEATH",   "Hitting a wall or yourself ends the run"},
        });
    }

    // ── Input ─────────────────────────────────────────────────────────────
    private void installKeys() {
        setFocusable(true);
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        bind(im, am, "up",    KeyEvent.VK_UP,    SnakeGame.UP);
        bind(im, am, "down",  KeyEvent.VK_DOWN,  SnakeGame.DOWN);
        bind(im, am, "left",  KeyEvent.VK_LEFT,  SnakeGame.LEFT);
        bind(im, am, "right", KeyEvent.VK_RIGHT, SnakeGame.RIGHT);
        bind(im, am, "w",     KeyEvent.VK_W,     SnakeGame.UP);
        bind(im, am, "s",     KeyEvent.VK_S,     SnakeGame.DOWN);
        bind(im, am, "a",     KeyEvent.VK_A,     SnakeGame.LEFT);
        bind(im, am, "d",     KeyEvent.VK_D,     SnakeGame.RIGHT);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");
        am.put("restart", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { newGame(); }
        });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "exit");
        am.put("exit", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { exitToMenu(); }
        });
    }
    private void bind(InputMap im, ActionMap am, String tag, int key, String dir) {
        im.put(KeyStroke.getKeyStroke(key, 0), tag);
        am.put(tag, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (game != null) game.makeMove(dir);
            }
        });
    }

    // ── Game lifecycle ───────────────────────────────────────────────────
    private void newGame() {
        if (timer != null) timer.stop();
        DataManager.Profile p = app.getCurrentUser();
        String nick = p == null ? "guest" : p.nick;
        game = new SnakeGame(nick);
        game.start();
        finished = false;
        started  = true;
        scoreLbl.setText("SCORE 0");
        lengthLbl.setText("LENGTH " + game.getSnakeLength());
        timer = new Timer(game.getCurrentDelay(), e -> tick());
        timer.start();
        board.repaint();
    }

    private void tick() {
        game.tick();
        timer.setDelay(game.getCurrentDelay());
        scoreLbl.setText("SCORE " + game.getScore());
        lengthLbl.setText("LENGTH " + game.getSnakeLength());
        if (game.isGameOver() && !finished) {
            finished = true;
            timer.stop();
            onGameOver();
        }
        board.repaint();
    }

    private void onGameOver() {
        AudioManager.get().playLose();
        DataManager.Profile p = app.getCurrentUser();
        int finalScore = game.getScore();
        if (p != null) DataManager.updateSnakeBest(p.nick, finalScore);
        bestLbl.setText("BEST  " + (p == null ? finalScore : DataManager.getSnakeBest(p.nick)));
        board.repaint();
    }

    private void exitToMenu() {
        if (timer != null) timer.stop();
        started = false;
        app.show(AppFrame.SCREEN_MENU);
    }

    // ── Board rendering ──────────────────────────────────────────────────
    private class BoardPanel extends JPanel {
        // dynamic geometry recomputed each paint
        private int cell    = BASE_CELL;
        private int boardW  = BASE_CELL * SnakeGame.GRID_COLS;
        private int boardH  = BASE_CELL * SnakeGame.GRID_ROWS;
        private int offsetX = 0;
        private int offsetY = 0;

        BoardPanel() {
            int w = SnakeGame.GRID_COLS * BASE_CELL + 2;
            int h = SnakeGame.GRID_ROWS * BASE_CELL + 2;
            setPreferredSize(new Dimension(w, h));
            setMinimumSize(new Dimension(
                    SnakeGame.GRID_COLS * 18 + 2,
                    SnakeGame.GRID_ROWS * 18 + 2));
            setBackground(Theme.BG_PANEL);
            setBorder(BorderFactory.createLineBorder(Theme.BORDER, 2));
        }

        /** Recompute cell size & centring offsets from current panel dims. */
        private void recomputeGeometry() {
            Insets in = getInsets();
            int availW = Math.max(1, getWidth()  - in.left - in.right);
            int availH = Math.max(1, getHeight() - in.top  - in.bottom);
            cell = Math.max(8, Math.min(availW / SnakeGame.GRID_COLS,
                                        availH / SnakeGame.GRID_ROWS));
            boardW = cell * SnakeGame.GRID_COLS;
            boardH = cell * SnakeGame.GRID_ROWS;
            offsetX = in.left + (availW - boardW) / 2;
            offsetY = in.top  + (availH - boardH) / 2;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            recomputeGeometry();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,    RenderingHints.VALUE_RENDER_QUALITY);
            g2.translate(offsetX, offsetY);

            // playfield background
            g2.setColor(Theme.BG_DARK);
            g2.fillRect(0, 0, boardW, boardH);

            // grid
            g2.setColor(new Color(0, 200, 255, 22));
            for (int r = 0; r <= SnakeGame.GRID_ROWS; r++)
                g2.drawLine(0, r * cell, boardW, r * cell);
            for (int c = 0; c <= SnakeGame.GRID_COLS; c++)
                g2.drawLine(c * cell, 0, c * cell, boardH);

            // neon border around playfield
            g2.setColor(Theme.NEON_GREEN.darker());
            g2.drawRect(0, 0, boardW - 1, boardH - 1);

            if (game == null) { g2.dispose(); return; }

            int pad = Math.max(2, cell / 8);

            // food
            int fx = game.getFoodCol() * cell + pad;
            int fy = game.getFoodRow() * cell + pad;
            int fs = cell - pad * 2;
            g2.setColor(Theme.NEON_PINK);
            g2.fillOval(fx, fy, fs, fs);
            g2.setColor(new Color(255, 220, 240));
            g2.fillOval(fx + fs / 4, fy + fs / 4, Math.max(2, fs / 4), Math.max(2, fs / 4));

            // snake
            java.util.List<SnakeQueue.Segment> segs = game.getSnakeSegments();
            int total = segs.size();
            int arc = Math.max(4, cell / 3);
            for (int i = 0; i < total; i++) {
                SnakeQueue.Segment s = segs.get(i);
                int x  = s.col * cell + pad;
                int y  = s.row * cell + pad;
                int sz = cell - pad * 2;
                if (i == total - 1) {
                    g2.setColor(Theme.NEON_GREEN);
                    g2.fillRoundRect(x, y, sz, sz, arc, arc);
                    drawEyes(g2, x, y, sz);
                } else {
                    int alpha = 220 - ((total - i) * 4);
                    if (alpha < 100) alpha = 100;
                    g2.setColor(new Color(57, 220, 80, alpha));
                    g2.fillRoundRect(x, y, sz, sz, arc - 2, arc - 2);
                }
            }

            if (finished) drawOverlay(g2, "GAME OVER",
                    "Final score  " + game.getScore() + "    Press R to restart");
            g2.dispose();
        }
        private void drawEyes(Graphics2D g2, int x, int y, int sz) {
            g2.setColor(Color.WHITE);
            int es = Math.max(2, sz / 5);
            int off = Math.max(2, sz / 10);
            int e1x, e1y, e2x, e2y;
            switch (game.getCurrentDirection()) {
                case SnakeGame.RIGHT -> { e1x = x+sz-es-off; e1y = y+off;         e2x = x+sz-es-off; e2y = y+sz-es-off; }
                case SnakeGame.LEFT  -> { e1x = x+off;       e1y = y+off;         e2x = x+off;       e2y = y+sz-es-off; }
                case SnakeGame.UP    -> { e1x = x+off;       e1y = y+off;         e2x = x+sz-es-off; e2y = y+off; }
                default              -> { e1x = x+off;       e1y = y+sz-es-off;   e2x = x+sz-es-off; e2y = y+sz-es-off; }
            }
            g2.fillOval(e1x, e1y, es, es);
            g2.fillOval(e2x, e2y, es, es);
        }
        private void drawOverlay(Graphics2D g2, String title, String sub) {
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(0, 0, boardW, boardH);
            g2.setFont(Theme.FONT_TITLE(Math.max(22f, cell * 1.3f)));
            g2.setColor(Theme.ERROR_RED);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(title);
            g2.drawString(title, (boardW - tw) / 2, boardH / 2 - 10);
            g2.setFont(Theme.FONT_MONO(Math.max(12f, cell * 0.55f)));
            g2.setColor(Theme.TEXT_PRIMARY);
            FontMetrics fm2 = g2.getFontMetrics();
            int sw = fm2.stringWidth(sub);
            g2.drawString(sub, (boardW - sw) / 2, boardH / 2 + 20);
        }
    }
}
