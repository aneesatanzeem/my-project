package arcadepro;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class LeaderboardScreen extends JPanel {

    private final AppFrame app;
    private JPanel tabBar;
    private JPanel contentArea;
    private String activeTab = "ttt";

    private static final Color GOLD   = new Color(255, 215,   0);
    private static final Color SILVER = new Color(192, 192, 192);
    private static final Color BRONZE = new Color(205, 127,  50);
    private static String rankLabel(int i) { return "#" + (i + 1); }
    private static Color rankColor(int i) {
        if (i == 0) return GOLD;
        if (i == 1) return SILVER;
        if (i == 2) return BRONZE;
        return Theme.TEXT_PRIMARY;
    }

    private static final String[] TAB_IDS    = { "ttt",        "aki",        "snake",  "puzzle"        };
    private static final String[] TAB_LABELS = { "TIC TAC TOE","AKINATOR",   "SNAKE",  "NUMBER PUZZLE" };
    private static final String[] SCORE_COLS = { "WINS",       "ROUNDS",     "SCORE",  "BEST SCORE"    };

    public LeaderboardScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(24, 30, 0, 30));

        JLabel title = UIComponents.titleLabel("LEADERBOARD", 18f, Theme.NEON_CYAN);
        UIComponents.NeonButton back = new UIComponents.NeonButton("← BACK", Theme.NEON_BLUE);
        back.setPreferredSize(new Dimension(110, 36));
        back.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(back,  BorderLayout.EAST);

        tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabBar.setOpaque(false);
        tabBar.setBorder(BorderFactory.createEmptyBorder(16, 30, 0, 30));
        buildTabs();

        contentArea = new JPanel(new BorderLayout());
        contentArea.setOpaque(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));

        add(topBar, BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout());
        mid.setOpaque(false);
        mid.add(tabBar,     BorderLayout.NORTH);
        mid.add(contentArea, BorderLayout.CENTER);
        add(mid, BorderLayout.CENTER);
    }

    private void buildTabs() {
        tabBar.removeAll();
        for (int i = 0; i < TAB_IDS.length; i++) {
            final String id    = TAB_IDS[i];
            final String label = TAB_LABELS[i];
            boolean active     = id.equals(activeTab);

            JLabel tab = new JLabel(label);
            tab.setFont(Theme.FONT_MONO(11f));
            tab.setForeground(active ? Theme.NEON_CYAN : Theme.TEXT_DIM);
            tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tab.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, active ? 2 : 0, 0, Theme.NEON_CYAN),
                    BorderFactory.createEmptyBorder(6, 20, 8, 20)
            ));

            tab.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    activeTab = id;
                    buildTabs();
                    tabBar.revalidate();
                    tabBar.repaint();
                    renderActive();
                }
                public void mouseEntered(MouseEvent e) { if (!id.equals(activeTab)) tab.setForeground(Theme.TEXT_PRIMARY); }
                public void mouseExited (MouseEvent e) { if (!id.equals(activeTab)) tab.setForeground(Theme.TEXT_DIM); }
            });

            tabBar.add(tab);

            if (i < TAB_IDS.length - 1) {
                JLabel sep = new JLabel("|");
                sep.setForeground(new Color(0, 80, 120));
                sep.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));
                tabBar.add(sep);
            }
        }
    }

    private void renderActive() {
        if      ("ttt".equals(activeTab)) renderTTT();
        else if ("aki".equals(activeTab)) renderAkinator();
        else                              renderGenericTable(activeTab);
    }

    // ── Detailed TTT leaderboard with full stats ──────────
    private void renderTTT() {
        contentArea.removeAll();

        List<DataManager.TTTStat> stats = DataManager.loadTTTStats();
        // Rank by composite score (wins*3 + draws - losses), tie-break by wins, then win-rate.
        stats.sort((a, b) -> {
            int s = Integer.compare(b.rankScore(), a.rankScore());
            if (s != 0) return s;
            int w = Integer.compare(b.wins, a.wins);
            if (w != 0) return w;
            return Double.compare(b.winRate(), a.winRate());
        });

        if (stats.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel msg = new JLabel("NO TIC TAC TOE GAMES PLAYED YET — START A MATCH!");
            msg.setFont(Theme.FONT_MONO(12f));
            msg.setForeground(Theme.TEXT_DIM);
            empty.add(msg);
            contentArea.add(empty, BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
            return;
        }

        String[] cols = { "RANK", "PLAYER", "NICKNAME", "WINS", "LOSSES", "DRAWS", "GAMES", "WIN %" };
        Object[][] data = new Object[stats.size()][cols.length];
                for (int i = 0; i < stats.size(); i++) {
            DataManager.TTTStat s = stats.get(i);
            data[i][0] = rankLabel(i);
            data[i][1] = s.name;
            data[i][2] = s.nick;
            data[i][3] = s.wins;
            data[i][4] = s.losses;
            data[i][5] = s.draws;
            data[i][6] = s.games();
            data[i][7] = String.format("%.1f%%", s.winRate());
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTTTTable(table);

        // header summary
        int totalGames = 0, totalWins = 0, totalDraws = 0;
        for (DataManager.TTTStat s : stats) { totalGames += s.games(); totalWins += s.wins; totalDraws += s.draws; }
        JLabel summary = new JLabel(String.format(
                "  %d players  •  %d games  •  %d wins  •  %d draws",
                stats.size(), totalGames, totalWins, totalDraws));
        summary.setFont(Theme.FONT_MONO(11f));
        summary.setForeground(Theme.TEXT_DIM);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JScrollPane scroll = UIComponents.darkScroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0, 80, 130), 1));

        UIComponents.GlowPanel wrapper = new UIComponents.GlowPanel(Theme.BORDER, 6);
        wrapper.setLayout(new BorderLayout());
        wrapper.add(scroll, BorderLayout.CENTER);

        contentArea.add(summary, BorderLayout.NORTH);
        contentArea.add(wrapper, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void styleTTTTable(JTable t) {
        t.setBackground(Theme.BG_PANEL);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_MONO(12f));
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0, 60, 100));
        t.setSelectionForeground(Theme.NEON_CYAN);
        t.setFillsViewportHeight(true);

        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(new Color(0, 20, 50));
        hdr.setForeground(Theme.TEXT_DIM);
        hdr.setFont(Theme.FONT_MONO(10f));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 80, 130)));
        hdr.setReorderingAllowed(false);

        int[] widths = { 60, 150, 120, 60, 70, 60, 60, 70 };
        for (int i = 0; i < widths.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(row % 2 == 0 ? Theme.BG_PANEL : new Color(0, 18, 48));
                setForeground(Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(Theme.FONT_MONO(12f));

                switch (col) {
                    case 0 -> {
                        setHorizontalAlignment(CENTER);
                        setFont(Theme.FONT_MONO(13f).deriveFont(java.awt.Font.BOLD));
                        setForeground(rankColor(row));
                    }
                    case 3 -> { setForeground(Theme.SUCCESS_GRN); setHorizontalAlignment(CENTER); }
                    case 4 -> { setForeground(Theme.ERROR_RED);   setHorizontalAlignment(CENTER); }
                    case 5 -> { setForeground(Theme.NEON_YELLOW); setHorizontalAlignment(CENTER); }
                    case 6 -> { setForeground(Theme.TEXT_DIM);    setHorizontalAlignment(CENTER); }
                    case 7 -> { setForeground(Theme.NEON_CYAN);   setHorizontalAlignment(CENTER); }
                    default -> setHorizontalAlignment(LEFT);
                }
                if (isSelected) { setBackground(new Color(0, 60, 100)); setForeground(Theme.NEON_CYAN); }
                return this;
            }
        });
    }


    // ── Akinator leaderboard with detailed stats ──────────
    private void renderAkinator() {
        contentArea.removeAll();
        java.util.List<DataManager.AkiStat> stats = DataManager.loadAkiStats();
        stats.sort((a, b) -> {
            int s1 = Integer.compare(b.rankScore(), a.rankScore());
            if (s1 != 0) return s1;
            int r = Integer.compare(b.rounds, a.rounds);
            if (r != 0) return r;
            return Double.compare(a.accuracy(), b.accuracy());
        });

        if (stats.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel msg = new JLabel("NO AKINATOR ROUNDS PLAYED YET — TEST THE NEURAL ENGINE!");
            msg.setFont(Theme.FONT_MONO(12f));
            msg.setForeground(Theme.TEXT_DIM);
            empty.add(msg);
            contentArea.add(empty, BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
            return;
        }

        String[] cols = { "RANK", "PLAYER", "NICKNAME", "ROUNDS", "GUESSED", "TAUGHT", "AI ACC %" };
        Object[][] data = new Object[stats.size()][cols.length];
                for (int i = 0; i < stats.size(); i++) {
            DataManager.AkiStat s = stats.get(i);
            data[i][0] = rankLabel(i);
            data[i][1] = s.name;
            data[i][2] = s.nick;
            data[i][3] = s.rounds;
            data[i][4] = s.correct;
            data[i][5] = s.taught;
            data[i][6] = String.format("%.1f%%", s.accuracy());
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleAkiTable(table);

        int totalRounds = 0, totalCorrect = 0, totalTaught = 0;
        for (DataManager.AkiStat s : stats) { totalRounds += s.rounds; totalCorrect += s.correct; totalTaught += s.taught; }
        JLabel summary = new JLabel(String.format(
                "  %d players  •  %d rounds  •  %d guessed by AI  •  %d taught to AI",
                stats.size(), totalRounds, totalCorrect, totalTaught));
        summary.setFont(Theme.FONT_MONO(11f));
        summary.setForeground(Theme.TEXT_DIM);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JScrollPane scroll = UIComponents.darkScroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0, 80, 130), 1));

        UIComponents.GlowPanel wrapper = new UIComponents.GlowPanel(Theme.NEON_PINK, 6);
        wrapper.setLayout(new BorderLayout());
        wrapper.add(scroll, BorderLayout.CENTER);

        contentArea.add(summary, BorderLayout.NORTH);
        contentArea.add(wrapper, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void styleAkiTable(JTable t) {
        t.setBackground(Theme.BG_PANEL);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_MONO(12f));
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0, 60, 100));
        t.setSelectionForeground(Theme.NEON_CYAN);
        t.setFillsViewportHeight(true);

        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(new Color(0, 20, 50));
        hdr.setForeground(Theme.TEXT_DIM);
        hdr.setFont(Theme.FONT_MONO(10f));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 80, 130)));
        hdr.setReorderingAllowed(false);

        int[] widths = { 60, 150, 120, 70, 80, 70, 80 };
        for (int i = 0; i < widths.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(row % 2 == 0 ? Theme.BG_PANEL : new Color(0, 18, 48));
                setForeground(Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(Theme.FONT_MONO(12f));
                switch (col) {
                    case 0 -> {
                        setHorizontalAlignment(CENTER);
                        setFont(Theme.FONT_MONO(13f).deriveFont(java.awt.Font.BOLD));
                        setForeground(rankColor(row));
                    }
                    case 3 -> { setForeground(Theme.NEON_CYAN);   setHorizontalAlignment(CENTER); }
                    case 4 -> { setForeground(Theme.SUCCESS_GRN); setHorizontalAlignment(CENTER); }
                    case 5 -> { setForeground(Theme.NEON_PINK);   setHorizontalAlignment(CENTER); }
                    case 6 -> { setForeground(Theme.NEON_YELLOW); setHorizontalAlignment(CENTER); }
                    default -> setHorizontalAlignment(LEFT);
                }
                if (isSelected) { setBackground(new Color(0, 60, 100)); setForeground(Theme.NEON_CYAN); }
                return this;
            }
        });
    }

    // ── Generic leaderboard (snake / puzzle) ──────────────
    private void renderGenericTable(String game) {
        contentArea.removeAll();

        List<DataManager.ScoreEntry> lb = DataManager.loadLeaderboard(game);
        int tabIdx = 0;
        for (int i = 0; i < TAB_IDS.length; i++) if (TAB_IDS[i].equals(game)) { tabIdx = i; break; }
        String scoreCol = SCORE_COLS[tabIdx];

        if (lb.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel msg = new JLabel("NO SCORES YET — PLAY A GAME FIRST!");
            msg.setFont(Theme.FONT_MONO(12f));
            msg.setForeground(Theme.TEXT_DIM);
            empty.add(msg);
            contentArea.add(empty, BorderLayout.CENTER);
        } else {
            String[] cols = { "RANK", "PLAYER", scoreCol };
            Object[][] data = new Object[lb.size()][3];
                        for (int i = 0; i < lb.size(); i++) {
                String rank = rankLabel(i);
                data[i][0] = rank;
                data[i][1] = lb.get(i).nick;
                data[i][2] = lb.get(i).score;
            }

            DefaultTableModel model = new DefaultTableModel(data, cols) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

            JTable table = new JTable(model);
            styleGenericTable(table);

            JScrollPane scroll = UIComponents.darkScroll(table);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(0, 80, 130), 1));

            UIComponents.GlowPanel wrapper = new UIComponents.GlowPanel(Theme.BORDER, 6);
            wrapper.setLayout(new BorderLayout());
            wrapper.add(scroll, BorderLayout.CENTER);
            contentArea.add(wrapper, BorderLayout.CENTER);
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void styleGenericTable(JTable t) {
        t.setBackground(Theme.BG_PANEL);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setFont(Theme.FONT_MONO(12f));
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0, 60, 100));
        t.setSelectionForeground(Theme.NEON_CYAN);
        t.setFillsViewportHeight(true);
        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(new Color(0, 20, 50));
        hdr.setForeground(Theme.TEXT_DIM);
        hdr.setFont(Theme.FONT_MONO(10f));
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 80, 130)));
        hdr.setReorderingAllowed(false);
        t.getColumnModel().getColumn(0).setPreferredWidth(60);
        t.getColumnModel().getColumn(0).setMaxWidth(70);
        t.getColumnModel().getColumn(2).setPreferredWidth(120);
        t.getColumnModel().getColumn(2).setMaxWidth(150);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(row % 2 == 0 ? Theme.BG_PANEL : new Color(0, 18, 48));
                setForeground(Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setFont(Theme.FONT_MONO(12f));
                if (col == 2) setForeground(Theme.NEON_CYAN);
                if (col == 0) {
                    setHorizontalAlignment(CENTER);
                    setFont(Theme.FONT_MONO(13f).deriveFont(java.awt.Font.BOLD));
                    setForeground(rankColor(row));
                } else setHorizontalAlignment(LEFT);
                if (isSelected) { setBackground(new Color(0, 60, 100)); setForeground(Theme.NEON_CYAN); }
                return this;
            }
        });
    }

    public void refresh() {
        activeTab = "ttt";
        buildTabs();
        tabBar.revalidate();
        tabBar.repaint();
        renderActive();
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
