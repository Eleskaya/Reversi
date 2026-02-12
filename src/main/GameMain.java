package main;

import javax.swing.SwingUtilities;
import ui.GameFrame;

/**
 * Application entry point.
 * Responsible for launching the UI on the Event Dispatch Thread.
 */

public class GameMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFrame game = new GameFrame();
            game.setVisible(true);
        });
    }
}
