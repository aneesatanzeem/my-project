package arcadepro;

import javax.swing.*;
import java.awt.*;

/**
 * Root JFrame — hosts all screens via CardLayout.
 * Screens: WELCOME, PROFILE, MENU, LEADERBOARD, PROFILE_MGMT
 */
public class AppFrame extends JFrame {

    public static final String SCREEN_WELCOME      = "WELCOME";
    public static final String SCREEN_PROFILE      = "PROFILE";
    public static final String SCREEN_MENU         = "MENU";
    public static final String SCREEN_LEADERBOARD  = "LEADERBOARD";
    public static final String SCREEN_PROFILE_MGMT = "PROFILE_MGMT";
    public static final String SCREEN_TICTACTOE    = "TICTACTOE";
    public static final String SCREEN_AKINATOR     = "AKINATOR";
    public static final String SCREEN_PUZZLE       = "PUZZLE";
    public static final String SCREEN_SNAKE        = "SNAKE";

    private final CardLayout   cardLayout  = new CardLayout();
    private final JPanel       cardPanel   = new JPanel(cardLayout);

    // Screens
    private WelcomeScreen     welcomeScreen;
    private ProfileScreen     profileScreen;
    private MenuScreen        menuScreen;
    private LeaderboardScreen leaderboardScreen;
    private ProfileMgmtScreen profileMgmtScreen;
    private TicTacToeScreen   ticTacToeScreen;
    private AkinatorScreen    akinatorScreen;
    private PuzzleScreen      puzzleScreen;
    private SnakeScreen       snakeScreen;

    // Currently logged-in user
    private DataManager.Profile currentUser;

    public AppFrame() {
        super("ARCADE PRO");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 820);
        setMinimumSize(new Dimension(960, 720));
        setLocationRelativeTo(null);
        setResizable(true);

        // Tray/taskbar icon colour via title
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        cardPanel.setBackground(Theme.BG_DARK);
        buildScreens();
        add(cardPanel);

        // Start at Welcome
        show(SCREEN_WELCOME);
    }

    private void buildScreens() {
        welcomeScreen     = new WelcomeScreen(this);
        profileScreen     = new ProfileScreen(this);
        menuScreen        = new MenuScreen(this);
        leaderboardScreen = new LeaderboardScreen(this);
        profileMgmtScreen = new ProfileMgmtScreen(this);
        ticTacToeScreen   = new TicTacToeScreen(this);
        akinatorScreen    = new AkinatorScreen(this);
        puzzleScreen      = new PuzzleScreen(this);
        snakeScreen       = new SnakeScreen(this);

        cardPanel.add(welcomeScreen,     SCREEN_WELCOME);
        cardPanel.add(profileScreen,     SCREEN_PROFILE);
        cardPanel.add(menuScreen,        SCREEN_MENU);
        cardPanel.add(leaderboardScreen, SCREEN_LEADERBOARD);
        cardPanel.add(profileMgmtScreen, SCREEN_PROFILE_MGMT);
        cardPanel.add(ticTacToeScreen,   SCREEN_TICTACTOE);
        cardPanel.add(akinatorScreen,    SCREEN_AKINATOR);
        cardPanel.add(puzzleScreen,      SCREEN_PUZZLE);
        cardPanel.add(snakeScreen,       SCREEN_SNAKE);
    }

    /** Navigate to a named screen. */
    public void show(String screen) {
        cardLayout.show(cardPanel, screen);

        // Centralized music control — stop on any game screen, resume otherwise.
        switch (screen) {
            case SCREEN_TICTACTOE, SCREEN_AKINATOR, SCREEN_PUZZLE, SCREEN_SNAKE ->
                AudioManager.get().stopBackground();
            default ->
                AudioManager.get().startBackground();
        }

        // Refresh dynamic screens on entry
        switch (screen) {
            case SCREEN_LEADERBOARD  -> leaderboardScreen.refresh();
            case SCREEN_PROFILE_MGMT -> profileMgmtScreen.showPinVerify();
            case SCREEN_WELCOME      -> welcomeScreen.startLoader();
            case SCREEN_TICTACTOE    -> ticTacToeScreen.onEnter();
            case SCREEN_AKINATOR     -> akinatorScreen.onEnter();
            case SCREEN_PUZZLE       -> puzzleScreen.onEnter();
            case SCREEN_SNAKE        -> snakeScreen.onEnter();
        }
    }

    // ── Session helpers ────────────────────────────────────
    public DataManager.Profile getCurrentUser() { return currentUser; }

    public void loginSuccess(DataManager.Profile profile) {
        currentUser = profile;
        menuScreen.refresh();
        show(SCREEN_MENU);
    }

    public void logout() {
        currentUser = null;
        profileScreen.reset();
        show(SCREEN_PROFILE);
    }
}
