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
 *     Extends {@link JFrame} to provide the native operating system window.
 *     It manages the high-level layout of the application.
 * </p>
 */
public class GameFrame extends JFrame {

    // Screen keys
    private static final String CARD_MENU     = "Menu";
    private static final String CARD_GAME     = "Game";
    private static final String CARD_SETTINGS = "Settings";
    private static final String CARD_HELP     = "Help";

    private  CardLayout cardLayout;
    private  JPanel mainContainer;

    // Game components
    private static ScoreBoardPanel scorePanel;
    private static BoardPanel boardPanel; // Logic + rendering panel

    public GameFrame() {
        setTitle("Reversi Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setLocationRelativeTo(null); // Center on screen
        setResizable(true);

        // 1. Setup layout
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(UIConstants.BG_COLOR);

        // 2. Initialize screens
        initMenuScreens();
        initGameScreen();

        // 3. Add to frame
        add(mainContainer);

        // 4. Start at menu
        showScreen(CARD_MENU);
    }

    private void initMenuScreens() {
        // Main Menu
        MainMenuPanel menuPanel = new MainMenuPanel(
                e -> startNewGame(),                 // new game
                e -> showScreen(CARD_GAME),          // load game
                e -> showScreen(CARD_SETTINGS),      // settings
                e -> showScreen(CARD_HELP),          // help
                e -> System.exit(0)            // exit
        );
        mainContainer.add(menuPanel, CARD_MENU);

        // Settings
        SettingsPanel settingsPanel = new SettingsPanel(cardLayout, mainContainer);
        mainContainer.add(settingsPanel, CARD_SETTINGS);

        // Help
        HelpPanel helpPanel = new HelpPanel(e -> showScreen(CARD_MENU));
        mainContainer.add(helpPanel, CARD_HELP);
    }
    private void initGameScreen() {
        // Wrapper with BorderLayout
        JPanel gameView = new JPanel(new BorderLayout());

        // A. ScoreBoard (top)
        scorePanel = new ScoreBoardPanel("Player 1", "Player 2");
        gameView.add(scorePanel, BorderLayout.NORTH);

        // B. Game board (center) - wrapped in BackgroundPanel for texture
        BoardBackgroundPanel boardWrapper = new BoardBackgroundPanel();
        boardWrapper.setLayout(new GridBagLayout());

        Board boardModel = new Board();
        boardPanel = new BoardPanel(boardModel, scorePanel);

        boardPanel.setPreferredSize(new Dimension(500, 500)); // Fixed size board

        boardWrapper.add(boardPanel);
        gameView.add(boardWrapper, BorderLayout.CENTER);

        // C. Back button (bottom)
        BoardBackgroundPanel bottomPanel = new BoardBackgroundPanel(); // Reuse background

        MarbleButton btnBack = new MarbleButton("Pause / Menu");
        btnBack.setPreferredSize(new Dimension(200, 40));
        btnBack.addActionListener(e -> showScreen(CARD_MENU));

        bottomPanel.add(btnBack);
        gameView.add(bottomPanel, BorderLayout.SOUTH);

        // Add the whole view to the card layout
        mainContainer.add(gameView, CARD_GAME);
    }

    private void showScreen(String name) {
        cardLayout.show(mainContainer, name);
    }

    private void startNewGame() {
        // 1. Update names based on mode
        boolean isPvE = (GameSettings.getInstance().gameType == GameSettings.GameType.PVE);
        String p2Name =  isPvE ? "CPU" : "Player 2";

        scorePanel.updateNames("Player 1", p2Name);

        // 2. Reset board logic
        if (boardPanel != null) {
            boardPanel.resetGame();
        }

        // 3. Switch view
        showScreen(CARD_GAME);
    }
}
