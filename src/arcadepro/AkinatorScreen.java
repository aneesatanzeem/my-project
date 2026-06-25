package arcadepro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Akinator screen. Re-imagined for the ArcadePro neon theme.
 *
 * Flow per round:
 *   1. Player thinks of a character.
 *   2. Engine asks 20 yes/no questions, refreshing live confidences.
 *   3. Engine guesses → player confirms (✓ correct) or types real name.
 *   4. If wrong / new name, engine teaches itself instantly without
 *      stopping the game. The next round can use the new knowledge.
 *
 * Stats per logged-in player: rounds, wins (correct guesses), accuracy.
 * Persisted via DataManager.recordAkiResult.
 */
public class AkinatorScreen extends JPanel {

    private final AppFrame app;
    private final AkinatorEngine engine = new AkinatorEngine();

    // Round state
    private double[] answers;
    private int      qIndex = 0;
    private boolean  awaitingFeedback = false;
    private int      lastGuessIdx     = -1;

    // Session counters
    private int sessionPlayed = 0;
    private int sessionWon    = 0;

    // UI
    private JLabel       playerLbl;
    private JLabel       progressLbl;
    private JLabel       questionLbl;
    private JLabel       statusLbl;
    private JLabel       sessionLbl;
    private JLabel       dbLbl;
    private JTextArea    consoleArea;
    private JPanel       answerBar;        // YES / NO
    private JPanel       feedbackBar;      // ✓ correct / type name + Train
    private UIComponents.NeonButton yesBtn, noBtn, correctBtn, trainBtn, newGameBtn;
    private JTextField   nameField;

    public AkinatorScreen(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    public void onEnter() {
        DataManager.Profile p = app.getCurrentUser();
        if (p == null) { app.show(AppFrame.SCREEN_MENU); return; }
        playerLbl.setText("PLAYER: " + p.nick.toUpperCase());
        sessionPlayed = 0; sessionWon = 0;
        startNewRound();
    }

    // ── UI BUILD ─────────────────────────────────────────────────────────

    private void buildUI() {
        // Header
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(20, 28, 8, 28));

        JLabel title = UIComponents.titleLabel("AKINATOR  ◈  NEURAL ENGINE", 18f, Theme.NEON_PINK);
        title.setHorizontalAlignment(SwingConstants.LEFT);

        UIComponents.NeonButton back = new UIComponents.NeonButton("← MENU", Theme.NEON_BLUE);
        back.setPreferredSize(new Dimension(110, 34));
        back.addActionListener(e -> app.show(AppFrame.SCREEN_MENU));

        playerLbl = new JLabel("PLAYER: —");
        playerLbl.setFont(Theme.FONT_MONO(11f));
        playerLbl.setForeground(Theme.TEXT_DIM);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(playerLbl);
        right.add(back);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        // Body — split: left = question card, right = neural console
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(4, 28, 24, 28));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;
        gc.insets = new Insets(0, 0, 0, 12);
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0.58;
        body.add(buildQuestionCard(), gc);

        gc.insets = new Insets(0, 12, 0, 0);
        gc.gridx = 1; gc.weightx = 0.42;
        body.add(buildConsoleCard(), gc);

        // Footer status
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 28, 18, 28));

        sessionLbl = new JLabel("SESSION  •  rounds: 0   correct: 0");
        sessionLbl.setFont(Theme.FONT_MONO(11f));
        sessionLbl.setForeground(Theme.TEXT_DIM);

        dbLbl = new JLabel("DATABASE  •  characters: " + engine.characterCount());
        dbLbl.setFont(Theme.FONT_MONO(11f));
        dbLbl.setForeground(Theme.NEON_CYAN);
        dbLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        footer.add(sessionLbl, BorderLayout.WEST);
        footer.add(dbLbl,      BorderLayout.EAST);

        add(top,    BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JComponent buildQuestionCard() {
        UIComponents.GlowPanel card = new UIComponents.GlowPanel(Theme.NEON_PINK, 12);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        progressLbl = new JLabel("QUESTION 1 / " + AkinatorEngine.QUESTIONS.length);
        progressLbl.setFont(Theme.FONT_MONO(10f));
        progressLbl.setForeground(Theme.TEXT_DIM);
        progressLbl.setAlignmentX(CENTER_ALIGNMENT);

        questionLbl = new JLabel("Think of a character...", SwingConstants.CENTER);
        questionLbl.setFont(Theme.FONT_TITLE(18f));
        questionLbl.setForeground(Theme.TEXT_PRIMARY);
        questionLbl.setAlignmentX(CENTER_ALIGNMENT);
        questionLbl.setBorder(new EmptyBorder(18, 0, 18, 0));

        // YES / NO bar
        answerBar = new JPanel(new GridLayout(1, 2, 14, 0));
        answerBar.setOpaque(false);
        yesBtn = new UIComponents.NeonButton("✓  YES",  Theme.NEON_GREEN);
        noBtn  = new UIComponents.NeonButton("✗  NO",   Theme.ERROR_RED);
        yesBtn.setPreferredSize(new Dimension(0, 46));
        noBtn .setPreferredSize(new Dimension(0, 46));
        yesBtn.addActionListener(e -> answer(1.0));
        noBtn .addActionListener(e -> answer(0.0));
        answerBar.add(yesBtn);
        answerBar.add(noBtn);

        // Feedback bar (shown after final guess)
        feedbackBar = new JPanel();
        feedbackBar.setOpaque(false);
        feedbackBar.setLayout(new BoxLayout(feedbackBar, BoxLayout.Y_AXIS));

        JLabel hint = new JLabel("Was I right? If not, type the real name:");
        hint.setFont(Theme.FONT_MONO(11f));
        hint.setForeground(Theme.NEON_CYAN);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        hint.setBorder(new EmptyBorder(0, 0, 8, 0));

        nameField = new UIComponents.NeonField(18);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        nameField.setAlignmentX(CENTER_ALIGNMENT);

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 12, 0));
        actionRow.setOpaque(false);
        correctBtn = new UIComponents.NeonButton("✓  YOU GUESSED IT", Theme.NEON_GREEN);
        trainBtn   = new UIComponents.NeonButton("↻  TRAIN & CONTINUE", Theme.NEON_PINK);
        correctBtn.setPreferredSize(new Dimension(0, 42));
        trainBtn  .setPreferredSize(new Dimension(0, 42));
        correctBtn.addActionListener(e -> confirmGuess());
        trainBtn  .addActionListener(e -> trainFromInput());
        actionRow.add(correctBtn);
        actionRow.add(trainBtn);

        feedbackBar.add(hint);
        feedbackBar.add(nameField);
        feedbackBar.add(Box.createVerticalStrut(10));
        feedbackBar.add(actionRow);
        feedbackBar.setVisible(false);

        // status line
        statusLbl = new JLabel(" ", SwingConstants.CENTER);
        statusLbl.setFont(Theme.FONT_MONO(11f));
        statusLbl.setForeground(Theme.NEON_YELLOW);
        statusLbl.setAlignmentX(CENTER_ALIGNMENT);
        statusLbl.setBorder(new EmptyBorder(12, 0, 8, 0));

        newGameBtn = new UIComponents.NeonButton("⟲  NEW ROUND", Theme.NEON_BLUE);
        newGameBtn.setPreferredSize(new Dimension(160, 36));
        newGameBtn.addActionListener(e -> startNewRound());
        JPanel ngWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ngWrap.setOpaque(false);
        ngWrap.add(newGameBtn);

        inner.add(progressLbl);
        inner.add(questionLbl);
        inner.add(answerBar);
        inner.add(Box.createVerticalStrut(10));
        inner.add(feedbackBar);
        inner.add(statusLbl);
        inner.add(Box.createVerticalGlue());
        inner.add(ngWrap);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildConsoleCard() {
        UIComponents.GlowPanel card = new UIComponents.GlowPanel(Theme.NEON_CYAN, 12);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel head = new JLabel("◢  NEURAL CONSOLE");
        head.setFont(Theme.FONT_MONO(10f));
        head.setForeground(Theme.NEON_CYAN);

        consoleArea = new JTextArea();
        consoleArea.setEditable(false);
        consoleArea.setBackground(new Color(2, 14, 32));
        consoleArea.setForeground(new Color(80, 255, 200));
        consoleArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        consoleArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        consoleArea.setLineWrap(false);

        JScrollPane sp = UIComponents.darkScroll(consoleArea);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0, 80, 130), 1));

        card.add(head, BorderLayout.NORTH);
        card.add(Box.createVerticalStrut(10), BorderLayout.WEST);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ── ROUND FLOW ───────────────────────────────────────────────────────

    private void startNewRound() {
        answers = new double[AkinatorEngine.QUESTIONS.length];
        qIndex  = 0;
        awaitingFeedback = false;
        lastGuessIdx = -1;

        questionLbl.setText("<html><div style='text-align:center;'>" +
                escape(AkinatorEngine.QUESTIONS[0]) + "</div></html>");
        progressLbl.setText("QUESTION 1 / " + AkinatorEngine.QUESTIONS.length);
        statusLbl.setText("Think of any character — I'll figure it out.");
        statusLbl.setForeground(Theme.NEON_YELLOW);

        answerBar.setVisible(true);
        feedbackBar.setVisible(false);
        nameField.setText("");

        renderRoster();
        updateLabels();
    }

    private void answer(double v) {
        if (awaitingFeedback) return;
        answers[qIndex] = v;
        qIndex++;

        renderPredictions();

        if (qIndex < AkinatorEngine.QUESTIONS.length) {
            questionLbl.setText("<html><div style='text-align:center;'>" +
                    escape(AkinatorEngine.QUESTIONS[qIndex]) + "</div></html>");
            progressLbl.setText("QUESTION " + (qIndex + 1) + " / " + AkinatorEngine.QUESTIONS.length);
        } else {
            finalizeGuess();
        }
    }

    private void finalizeGuess() {
        awaitingFeedback = true;
        double[] pred = engine.predict(answers);
        int best = 0;
        for (int i = 1; i < pred.length; i++) if (pred[i] > pred[best]) best = i;
        lastGuessIdx = best;

        String guess = engine.all().get(best).name;
        double conf  = pred[best] * 100.0;

        progressLbl.setText("FINAL PREDICTION");
        questionLbl.setText("<html><div style='text-align:center;'>" +
                "<span style='color:#ff006e'>" + escape(guess.toUpperCase()) + "</span><br>" +
                "<span style='font-size:10px; color:#5082aa;'>confidence " +
                String.format("%.1f%%", conf) + "</span></div></html>");

        answerBar.setVisible(false);
        feedbackBar.setVisible(true);
        nameField.setText(guess);
        nameField.selectAll();
        statusLbl.setText("If I'm right, hit ✓. Otherwise correct me and I'll learn live.");
        statusLbl.setForeground(Theme.NEON_CYAN);
    }

    private void confirmGuess() {
        if (!awaitingFeedback || lastGuessIdx < 0) return;
        String guessed = engine.all().get(lastGuessIdx).name;
        AkinatorEngine.TeachResult r = engine.teach(guessed, answers, true);
        sessionPlayed++; sessionWon++;
        DataManager.recordAkiResult(currentName(), currentNick(), true);
        AudioManager.get().playWin();

        statusLbl.setText("✓ Correct! Locked in: " + r.finalName);
        statusLbl.setForeground(Theme.SUCCESS_GRN);
        endRound();
    }

    private void trainFromInput() {
        if (!awaitingFeedback) return;
        String typed = nameField.getText();
        String norm  = AkinatorEngine.normalizeName(typed);
        if (norm.isEmpty()) {
            statusLbl.setText("Enter a character name first.");
            statusLbl.setForeground(Theme.ERROR_RED);
            return;
        }

        // Did user simply confirm the same character (case-insensitive)?
        String guessedName = engine.all().get(lastGuessIdx).name;
        boolean wasCorrect = guessedName.equalsIgnoreCase(norm);

        AkinatorEngine.TeachResult r = engine.teach(typed, answers, wasCorrect);
        sessionPlayed++;
        if (wasCorrect) sessionWon++;
        DataManager.recordAkiResult(currentName(), currentNick(), wasCorrect);
        if (wasCorrect) AudioManager.get().playWin(); else AudioManager.get().playLose();

        if (wasCorrect) {
            statusLbl.setText("✓ Correct! Re-trained on " + r.finalName);
            statusLbl.setForeground(Theme.SUCCESS_GRN);
        } else if (r.added) {
            statusLbl.setText("↻ Learned NEW character: " + r.finalName + "  (DB: " + engine.characterCount() + ")");
            statusLbl.setForeground(Theme.NEON_PINK);
        } else {
            statusLbl.setText("↻ Updated existing entry: " + r.finalName + "  (no duplicate created)");
            statusLbl.setForeground(Theme.NEON_YELLOW);
        }
        endRound();
    }

    private void endRound() {
        awaitingFeedback = false;
        feedbackBar.setVisible(false);
        answerBar.setVisible(false);
        renderPredictions();
        updateLabels();
        // auto-advance after a short delay
        Timer t = new Timer(1400, e -> startNewRound());
        t.setRepeats(false);
        t.start();
    }

    // ── CONSOLE OUTPUT ───────────────────────────────────────────────────

    private void renderRoster() {
        StringBuilder sb = new StringBuilder();
        sb.append("◢  TARGET DATABASE\n");
        sb.append("══════════════════════════════\n");
        List<AkinatorEngine.Character> all = engine.all();
        for (int i = 0; i < all.size(); i++) {
            sb.append(String.format("  %02d. %s%n", i + 1, all.get(i).name));
        }
        sb.append("\nTotal characters: ").append(all.size()).append('\n');
        sb.append("Network: ").append(AkinatorEngine.QUESTIONS.length)
          .append(" → 18 → ").append(all.size()).append(" neurons\n");
        consoleArea.setText(sb.toString());
        consoleArea.setCaretPosition(0);
    }

    private void renderPredictions() {
        double[] p = engine.predict(answers);
        // collect indices sorted by confidence desc, take top 8
        Integer[] order = new Integer[p.length];
        for (int i = 0; i < p.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Double.compare(p[b], p[a]));
        int top = Math.min(10, p.length);

        StringBuilder sb = new StringBuilder();
        sb.append("◢  ANALYZING NEURAL PATTERNS  •  Q ").append(qIndex)
          .append("/").append(AkinatorEngine.QUESTIONS.length).append('\n');
        sb.append("══════════════════════════════\n");

        for (int i = 0; i < top; i++) {
            int idx = order[i];
            String name = engine.all().get(idx).name;
            sb.append(String.format("  %-18s %s %5.1f%%%n",
                    truncate(name, 18), bar(p[idx]), p[idx] * 100));
        }
        sb.append("\n").append(top).append(" / ").append(p.length).append(" candidates shown");
        consoleArea.setText(sb.toString());
        consoleArea.setCaretPosition(0);
    }

    private static String truncate(String s, int max) {
        if (s.length() <= max) return s;
        return s.substring(0, max - 1) + "…";
    }

    private static String bar(double pct) {
        int n = Math.max(0, Math.min(10, (int) Math.round(pct * 10)));
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 10; i++) sb.append(i < n ? '█' : '·');
        sb.append(']');
        return sb.toString();
    }

    private void updateLabels() {
        sessionLbl.setText(String.format("SESSION  •  rounds: %d   correct: %d   accuracy: %s",
                sessionPlayed, sessionWon,
                sessionPlayed == 0 ? "—" : String.format("%.0f%%", sessionWon * 100.0 / sessionPlayed)));
        dbLbl.setText("DATABASE  •  characters: " + engine.characterCount());
    }

    private String currentName() { return app.getCurrentUser() == null ? "" : app.getCurrentUser().name; }
    private String currentNick() { return app.getCurrentUser() == null ? "" : app.getCurrentUser().nick; }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // grid background
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(255, 0, 110, 6));
        for (int x = 0; x < getWidth(); x += 40)  g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
    }
}
