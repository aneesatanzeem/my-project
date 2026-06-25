package arcadepro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * 2048 Number-Puzzle screen integrated into ArcadePro.
 *
 * Controls:  Arrow keys / WASD to slide.  R = reset.  Esc / "← MENU" to exit.
 * Win:       reach the 2048 tile  → playWin() + score saved.
 * Lose:      board full, no moves  → playLose() + score saved.
 * Persistence: best score is saved on the user's profile via DataManager,
 *              and every finished run is added to the "puzzle" leaderboard.
 */
public class PuzzleScreen extends JPanel {

    private static final int SIZE = 4;
    private final AppFrame app;
    private final int[][] grid = new int[SIZE][SIZE];
    private int     score    = 0;
    private boolean gameOver = false;
    private boolean won      = false;
    private boolean finished = false;   // result already recorded

    private BoardPanel boardPanel;
    private JLabel     scoreLbl;
    private JLabel     bestLbl;
    private JLabel     statusLbl;
    private final Random rng = new Random();

    public PuzzleScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
        installKeys();
    }

    /** Called by AppFrame whenever this screen becomes visible. */
    public void onEnter() {
        DataManager.Profile p = app.getCurrentUser();
        if (p == null) { app.show(AppFrame.SCREEN_MENU); return; }
        bestLbl.setText("BEST  " + DataManager.getPuzzleBest(p.nick));
        resetGame();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    // ── UI ────────────────────────────────────────────────────────────────

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 24, 8, 24));

        JLabel title = UIComponents.titleLabel("■  2048 PUZZLE", 28f, Theme.NEON_GREEN);
        header.add(title, BorderLayout.WEST);

        UIComponents.NeonButton menuBtn = new UIComponents.NeonButton("← MENU", Theme.NEON_BLUE);
        menuBtn.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));
        header.add(menuBtn, BorderLayout.EAST);

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 24, 12, 24));
        scoreLbl  = statBox("SCORE 0",  Theme.NEON_CYAN);
        bestLbl   = statBox("BEST  0",  Theme.NEON_PINK);
        statusLbl = statBox("MERGE TO 2048", Theme.NEON_YELLOW);
        stats.add(scoreLbl);
        stats.add(bestLbl);
        stats.add(statusLbl);

        // Board
        boardPanel = new BoardPanel();
        JPanel boardWrap = new JPanel(new GridBagLayout());
        boardWrap.setOpaque(false);
        boardWrap.add(boardPanel);

        // Footer controls
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 14));
        footer.setOpaque(false);
        UIComponents.NeonButton reset = new UIComponents.NeonButton("RESET", Theme.NEON_GREEN);
        reset.addActionListener(e -> { resetGame(); requestFocusInWindow(); });
        UIComponents.NeonButton how = new UIComponents.NeonButton("HOW TO PLAY", Theme.NEON_PURPLE);
        how.addActionListener(e -> showHelp());
        footer.add(reset);
        footer.add(how);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(stats,  BorderLayout.SOUTH);

        add(north,     BorderLayout.NORTH);
        add(boardWrap, BorderLayout.CENTER);
        add(footer,    BorderLayout.SOUTH);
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
        HelpDialog.show(app, "■  2048 PUZZLE — HOW TO PLAY", Theme.NEON_GREEN, new String[][]{
            {"MOVE",    "Arrow keys or W A S D slide every tile"},
            {"MERGE",   "Two equal tiles touching combine into their sum"},
            {"WIN",     "Reach the 2048 tile to claim victory"},
            {"LOSE",    "Board full with no legal moves ends the run"},
            {"RESET",   "Press R or click RESET to start over"},
            {"SCORE",   "Every merge adds the new tile value to your score"},
        });
    }

    // ── Input ─────────────────────────────────────────────────────────────

    private void installKeys() {
        setFocusable(true);
        InputMap  im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        bindMove(im, am, "left",  KeyEvent.VK_LEFT,  0);
        bindMove(im, am, "right", KeyEvent.VK_RIGHT, 1);
        bindMove(im, am, "up",    KeyEvent.VK_UP,    2);
        bindMove(im, am, "down",  KeyEvent.VK_DOWN,  3);
        bindMove(im, am, "a",     KeyEvent.VK_A,     0);
        bindMove(im, am, "d",     KeyEvent.VK_D,     1);
        bindMove(im, am, "w",     KeyEvent.VK_W,     2);
        bindMove(im, am, "s",     KeyEvent.VK_S,     3);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "reset");
        am.put("reset", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { resetGame(); }
        });
    }
    private void bindMove(InputMap im, ActionMap am, String tag, int keyCode, int dir) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), tag);
        am.put(tag, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { handleMove(dir); }
        });
    }

    // ── Game logic ────────────────────────────────────────────────────────

    private void resetGame() {
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) grid[r][c] = 0;
        score = 0; gameOver = false; won = false; finished = false;
        spawn(); spawn();
        scoreLbl.setText("SCORE " + score);
        statusLbl.setText("MERGE TO 2048");
        statusLbl.setForeground(Theme.NEON_YELLOW);
        boardPanel.repaint();
    }

    private void handleMove(int dir) {
        if (gameOver) return;
        if (move(dir)) {
            spawn();
            scoreLbl.setText("SCORE " + score);
            checkEnd();
            boardPanel.repaint();
        }
    }

    private boolean move(int dir) {
        boolean moved = false;
        for (int i = 0; i < SIZE; i++) {
            int[] line = new int[SIZE];
            if (dir == 0 || dir == 1) {
                for (int j = 0; j < SIZE; j++) line[j] = grid[i][j];
                if (dir == 1) reverse(line);
                if (slideMerge(line)) moved = true;
                if (dir == 1) reverse(line);
                for (int j = 0; j < SIZE; j++) grid[i][j] = line[j];
            } else {
                for (int j = 0; j < SIZE; j++) line[j] = grid[j][i];
                if (dir == 3) reverse(line);
                if (slideMerge(line)) moved = true;
                if (dir == 3) reverse(line);
                for (int j = 0; j < SIZE; j++) grid[j][i] = line[j];
            }
        }
        return moved;
    }
    private void reverse(int[] a) {
        for (int i = 0, j = a.length - 1; i < j; i++, j--) { int t=a[i]; a[i]=a[j]; a[j]=t; }
    }
    private boolean slideMerge(int[] row) {
        boolean changed = false;
        int last = 0;
        for (int i = 0; i < SIZE; i++) {
            if (row[i] != 0) {
                if (i != last) { row[last] = row[i]; row[i] = 0; changed = true; }
                last++;
            }
        }
        for (int i = 0; i < SIZE - 1; i++) {
            if (row[i] != 0 && row[i] == row[i + 1]) {
                row[i] *= 2;
                score += row[i];
                if (row[i] == 2048) won = true;
                row[i + 1] = 0;
                for (int j = i + 1; j < SIZE - 1; j++) { row[j] = row[j+1]; row[j+1] = 0; }
                changed = true;
            }
        }
        return changed;
    }
    private void spawn() {
        boolean full = true;
        for (int[] r : grid) for (int v : r) if (v == 0) { full = false; break; }
        if (full) return;
        while (true) {
            int r = rng.nextInt(SIZE), c = rng.nextInt(SIZE);
            if (grid[r][c] == 0) { grid[r][c] = (rng.nextInt(10) == 0) ? 4 : 2; return; }
        }
    }
    private boolean anyMovesLeft() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == 0) return true;
                if (r + 1 < SIZE && grid[r][c] == grid[r+1][c]) return true;
                if (c + 1 < SIZE && grid[r][c] == grid[r][c+1]) return true;
            }
        return false;
    }
    private void checkEnd() {
        if (won && !finished)         finishRun(true);
        else if (!anyMovesLeft())     { gameOver = true; if (!finished) finishRun(false); }
    }
    private void finishRun(boolean playerWon) {
        finished = true;
        DataManager.Profile p = app.getCurrentUser();
        if (p != null) {
            DataManager.addScore("puzzle", p.nick, score);
            DataManager.updatePuzzleBest(p.nick, score);
            bestLbl.setText("BEST  " + DataManager.getPuzzleBest(p.nick));
        }
        if (playerWon) {
            AudioManager.get().playWin();
            statusLbl.setText("YOU WIN!  " + score);
            statusLbl.setForeground(Theme.SUCCESS_GRN);
        } else {
            AudioManager.get().playLose();
            statusLbl.setText("GAME OVER  " + score);
            statusLbl.setForeground(Theme.ERROR_RED);
        }
    }

    // ── Board rendering ───────────────────────────────────────────────────

    private class BoardPanel extends JPanel {
        BoardPanel() {
            setPreferredSize(new Dimension(420, 420));
            setBackground(Theme.BG_PANEL);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int pad = 12;
            int cell = (Math.min(w, h) - pad * (SIZE + 1)) / SIZE;
            int gridSize = cell * SIZE + pad * (SIZE + 1);
            int x0 = (w - gridSize) / 2, y0 = (h - gridSize) / 2;

            // Outer board frame
            g2.setColor(new Color(0, 60, 120));
            g2.fillRoundRect(x0, y0, gridSize, gridSize, 16, 16);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(x0, y0, gridSize, gridSize, 16, 16);

            for (int r = 0; r < SIZE; r++) {
                for (int c = 0; c < SIZE; c++) {
                    int x = x0 + pad + c * (cell + pad);
                    int y = y0 + pad + r * (cell + pad);
                    int v = grid[r][c];
                    Color bg  = tileColor(v);
                    Color fg  = (v == 0) ? Theme.TEXT_DIM : Theme.BG_DARK;
                    g2.setColor(bg);
                    g2.fillRoundRect(x, y, cell, cell, 12, 12);
                    g2.setColor(bg.darker());
                    g2.drawRoundRect(x, y, cell, cell, 12, 12);
                    if (v != 0) {
                        String s = String.valueOf(v);
                        int fs = (v < 100) ? 30 : (v < 1000) ? 26 : 22;
                        g2.setFont(Theme.FONT_LABEL(fs));
                        g2.setColor(fg);
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(s,
                            x + (cell - fm.stringWidth(s)) / 2,
                            y + (cell + fm.getAscent() - fm.getDescent()) / 2);
                    }
                }
            }
            g2.dispose();
        }
        private Color tileColor(int v) {
            switch (v) {
                case 0:    return new Color(0, 30, 80);
                case 2:    return new Color(180, 220, 255);
                case 4:    return new Color(120, 200, 255);
                case 8:    return new Color(80,  200, 230);
                case 16:   return new Color(80,  255, 180);
                case 32:   return new Color(160, 255, 80);
                case 64:   return new Color(255, 220, 70);
                case 128:  return new Color(255, 170, 60);
                case 256:  return new Color(255, 120, 80);
                case 512:  return new Color(255, 80,  140);
                case 1024: return new Color(220, 60,  220);
                case 2048: return new Color(120, 60,  255);
                default:   return new Color(80,  20,  140);
            }
        }
    }
}
