package ui;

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
        setResizable(false); // Cannot make full screen (yet)

        // Set the background color of the content pane
        getContentPane().setBackground(UIConstants.BG_COLOR);

        // Layout manager (BorderLayout is best for main windows)
        setLayout(new BorderLayout());
    }
}
