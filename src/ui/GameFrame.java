package ui;

import model.Board; // import model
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

    public GameFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("Reversi Game");
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setResizable(true);

        // Set the background color of the content pane
        getContentPane().setBackground(UIConstants.BG_COLOR);

        // Layout manager (BorderLayout is best for main windows)
        setLayout(new BorderLayout());

        // 1. Initialize the model
        Board board = new Board();

        // 2. Create ScoreBoardPanel
        ScoreBoardPanel scorePanel = new ScoreBoardPanel("Black", "White");

        // 3. Initialize the view (injecting the model)
        BoardPanel boardPanel = new BoardPanel(board, scorePanel);

        // 4. Add to the center of the window
        add(boardPanel, BorderLayout.CENTER);
        add(scorePanel, BorderLayout.NORTH); // put score at the top

    }
}
