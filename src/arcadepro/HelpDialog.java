package arcadepro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Themed help/rules dialog used by Puzzle, Snake and other games.
 * Renders a neon-bordered panel with a title bar and a clean two-column
 * key/value rules table. Replaces the previous JOptionPane.HTML dialogs.
 */
public final class HelpDialog {
    private HelpDialog() {}

    public static void show(Window owner, String title, Color accent, String[][] rows) {
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setBackground(new Color(0, 0, 0, 0));

        UIComponents.GlowPanel root = new UIComponents.GlowPanel(accent, 14);
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(20, 26, 20, 26));

        // Title
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_TITLE(20f));
        titleLbl.setForeground(accent);
        titleLbl.setBorder(new EmptyBorder(0, 0, 12, 0));

        // Body
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 18);
        gc.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < rows.length; i++) {
            gc.gridy = i; gc.gridx = 0; gc.weightx = 0;
            JLabel k = new JLabel(rows[i][0]);
            k.setFont(Theme.FONT_LABEL(11f));
            k.setForeground(accent);
            body.add(k, gc);

            gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            JLabel v = new JLabel(rows[i][1]);
            v.setFont(Theme.FONT_BODY(13f));
            v.setForeground(Theme.TEXT_PRIMARY);
            body.add(v, gc);
            gc.fill = GridBagConstraints.NONE;
        }

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 0, 0, 0));
        UIComponents.NeonButton ok = new UIComponents.NeonButton("GOT IT", accent);
        ok.setPreferredSize(new Dimension(140, 38));
        ok.addActionListener(e -> d.dispose());
        footer.add(ok);

        root.add(titleLbl, BorderLayout.NORTH);
        root.add(body,     BorderLayout.CENTER);
        root.add(footer,   BorderLayout.SOUTH);

        d.setContentPane(root);
        d.pack();
        d.setSize(Math.max(d.getWidth(), 460), d.getHeight());
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }
}
