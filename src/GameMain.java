import javax.swing.*;
import java.awt.*;

import model.Board;
import model.GameSettings;
import screens.*;
import ui.*;

/**
 * Application entry point.
 */

public class GameMain {
    private static CardLayout cardLayout;
    private static JPanel mainContainer;

    // Panel keys for CardLayout
    private static final String CARD_MENU = "Menu";
    private static final String CARD_GAME = "Game";
    private static final String CARD_SETTINGS = "Settings";
    private static final String CARD_HELP = "Help";

    // Game components
    private static BoardPanel gameBoardPanel; // Logic + rendering panel
    private static ScoreBoardPanel scorePanel;

    public static void main(String[] args) {
        // Ensure UI is created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Reversi game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        frame.setLocationRelativeTo(null);

        // 1. Setup CardLayout
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // 2. Initialize screens

        // A. Main Menu
        MainMenuPanel menuPanel = new MainMenuPanel(
                e -> startNewGame(),                // new game
                e -> showGameScreen(),              // load game
                e -> showScreen(CARD_SETTINGS),     // settings
                e -> showScreen(CARD_HELP),         // help
                e -> System.exit(0)           // exit
        );

        // B. Game screen
        JPanel gameContainer = createGameScreen();

        // C. Settings screen
        // (DID NOT COMMIT SETTINGSPANEL)
        SettingsPanel settingsPanel = new SettingsPanel(cardLayout, mainContainer);

        // D. Help screen
        HelpPanel helpPanel = new HelpPanel(e -> showScreen(CARD_MENU));

        // 3. Add to deck
        mainContainer.add(menuPanel, CARD_MENU);
        mainContainer.add(gameContainer, CARD_GAME);
        mainContainer.add(settingsPanel, CARD_SETTINGS);
        mainContainer.add(helpPanel, CARD_HELP);

        // 4. Show menu first
        frame.add(mainContainer);
        frame.setVisible(true);
    }

    private static JPanel createGameScreen() {
        // Wrapper with BorderLayout
        JPanel gameView = new JPanel(new BorderLayout());

        // 1. ScoreBoard (top)
        scorePanel = new ScoreBoardPanel("Player 1", "Player 2");
        gameView.add(scorePanel, BorderLayout.NORTH);

        // 2. Game board (center)
        // Use a wrapper to keep it centered and looking nice
        BoardBackgroundPanel boardWrapper = new BoardBackgroundPanel();
        boardWrapper.setLayout(new GridBagLayout());

        Board boardModel = new Board();
        gameBoardPanel = new BoardPanel(boardModel, scorePanel);
        gameBoardPanel.setPreferredSize(new Dimension(500, 500)); // Fixed size board

        boardWrapper.add(gameBoardPanel);
        gameView.add(boardWrapper, BorderLayout.CENTER);

        // 3. Back button (bottom)
        JPanel bottomPanel = new BoardBackgroundPanel(); // Reuse background
        ui.MarbleButton btnBack = new ui.MarbleButton("Pause / Menu");
        btnBack.setPreferredSize(new Dimension(200, 40));
        btnBack.addActionListener(e -> showScreen(CARD_MENU));
        bottomPanel.add(btnBack);

        gameView.add(bottomPanel, BorderLayout.SOUTH);

        return gameView;
    }

    // --- NAVIGATION HELPERS ---
    private static void showScreen(String name) {
        cardLayout.show(mainContainer, name);
    }

    private static void startNewGame() {
        // 1. Update names based on mode
        String p2Name = (GameSettings.getInstance().gameType == GameSettings.GameType.PVE) ? "CPU" : "Player 2";
        scorePanel.updateNames("Player 1", p2Name);

        // 2. Reset board logic
        if (gameBoardPanel != null) {
            gameBoardPanel.resetGame();
        }

        // 3. Switch view
        showScreen(CARD_GAME);
    }

    private static void showGameScreen() {
        // switch without resetting (resume)
        showScreen(CARD_GAME);
    }


}
