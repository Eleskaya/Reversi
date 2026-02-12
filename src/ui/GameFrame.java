package ui;

import model.Board;
import model.GameSettings;
import screens.HelpPanel;
import screens.MainMenuPanel;
import screens.SettingsPanel;
import javax.swing.*;
import java.awt.*;

/**
 * The main application window.
 * <p>
 * Extends {@link JFrame} to provide the native operating system window.
 * It manages the high-level layout of the application.
 * </p>
 */
public class GameFrame extends JFrame {

    // --- NAVIGATION KEYS ---
    private static final String CARD_MENU     = "Menu";
    private static final String CARD_GAME     = "Game";
    private static final String CARD_SETTINGS = "Settings";
    private static final String CARD_HELP     = "Help";

    // --- LAYOUT MANAGERS ---
    private final CardLayout cardLayout;
    private final JPanel mainContainer;

    // --- GAME COMPONENTS ---
    private ScoreBoardPanel scorePanel;
    private BoardPanel boardPanel;

    public GameFrame() {
        setTitle("Reversi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setLocationRelativeTo(null); // Center on screen
        setResizable(true);

        // 1. Setup layout
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(UIConstants.BG_COLOR);

        // 2. Initialize screens
        initGameScreen();
        initMenuScreens();

        // 3. Finalize
        add(mainContainer);
        showScreen(CARD_MENU);
    }

    private void initMenuScreens() {
        // A. Main menu (routing logic)
        MainMenuPanel menuPanel = new MainMenuPanel(
                e -> startNewGame(),                 // New game
                e -> showScreen(CARD_GAME),          // Load/resume
                e -> showScreen(CARD_SETTINGS),      // Settings
                e -> showScreen(CARD_HELP),          // Help
                e -> System.exit(0)            // Exit
        );
        mainContainer.add(menuPanel, CARD_MENU);

        // B. Settings
        SettingsPanel settingsPanel = new SettingsPanel(
                cardLayout,
                mainContainer,
                () -> (boardPanel != null && boardPanel.isGameInProgress())
        );
        mainContainer.add(settingsPanel, CARD_SETTINGS);

        // C. Help
        HelpPanel helpPanel = new HelpPanel(e -> showScreen(CARD_MENU));
        mainContainer.add(helpPanel, CARD_HELP);
    }

    private void initGameScreen() {
        // Wrapper with BorderLayout to organize the game view
        JPanel gameView = new JPanel(new BorderLayout());

        // 1. ScoreBoard (top)
        scorePanel = new ScoreBoardPanel("Player 1", "Player 2");
        gameView.add(scorePanel, BorderLayout.NORTH);

        // 2. Game board (center) - wrapped in BackgroundPanel for texture
        BoardBackgroundPanel boardWrapper = new BoardBackgroundPanel();
        boardWrapper.setLayout(new GridBagLayout());

        Board boardModel = new Board();
        boardPanel = new BoardPanel(boardModel, scorePanel);
        boardPanel.setPreferredSize(new Dimension(500, 500)); // Fixed size board

        boardWrapper.add(boardPanel);
        gameView.add(boardWrapper, BorderLayout.CENTER);

        // 3. Back button (bottom)
        BoardBackgroundPanel bottomPanel = new BoardBackgroundPanel(); // Reuse background

        MarbleButton btnBack = new MarbleButton("Pause / Menu");
        btnBack.setPreferredSize(new Dimension(200, 40));
        btnBack.addActionListener(e -> showScreen(CARD_MENU));

        bottomPanel.add(btnBack);
        gameView.add(bottomPanel, BorderLayout.SOUTH);

        // Add the assembled view to the card layout
        mainContainer.add(gameView, CARD_GAME);
    }

    private void showScreen(String name) {
        cardLayout.show(mainContainer, name);
    }

    private void startNewGame() {
        // 1. Update names based on mode (PvP or PvE)
        boolean isPvE = (GameSettings.getInstance().gameType == GameSettings.GameType.PVE);
        String p2Name = isPvE ? "CPU" : "Player 2";

        scorePanel.updateNames("Player 1", p2Name);

        // 2. Reset board logic
        if (boardPanel != null) {
            boardPanel.resetGame();
        }

        // 3. Switch view
        showScreen(CARD_GAME);
    }
}
