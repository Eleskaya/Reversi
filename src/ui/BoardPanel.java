package ui;

import model.Board;
import model.GameSettings; // To access Singleton settings
import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {
    private final Board board;

    public BoardPanel(Board board) {
        this.board = board;
        // Set a default background (behind the board)
        setBackground(UIConstants.PANEL_COLOR);
    }

    /**
     * The drawing engine.
     * This method is called automatically by Swing whenever the window is resized or repainted.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Important: Clear the screen first!

        Graphics2D g2 = (Graphics2D) g;
        // Turn on "Anti-aliasing" for smooth circles
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoard(g2);
    }

    private void drawBoard(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();

        // Dynamic resizing: calculate cell size based on smallest dimension
        // This ensures the board stays square even if the window is resized
        int cellSize = Math.min(w, h) / Board.ROWS;

        // Centering logic: calculate offsets to keep board in the middle
        int xOffset = (w - (cellSize * Board.COLS)) / 2;
        int yOffset = (h - (cellSize * Board.ROWS)) / 2;

        // 1. Draw the background
        Color[] theme = GameSettings.getInstance().getThemeColors();
        g2.setColor(theme[0]);
        g2.fillRect(xOffset, yOffset, cellSize * Board.COLS, cellSize * Board.ROWS);

        // 2. Loop through every cell to draw grid lines and pieces
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                // Calculate pixel coordinates for this cell
                int x = xOffset + c * cellSize;
                int y = yOffset + r * cellSize;

                // Draw grid lines
                g2.setColor(new Color(0, 0, 0, 50)); // Semi-transparent black
                g2.drawRect(x, y, cellSize, cellSize);

                // Draw piece
                int piece = board.getPiece(r, c);
                if (piece != 0) {
                    drawPiece(g2, x, y, cellSize, piece);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2, int x, int y, int size, int playerID) {
        int padding = size / 8; // Leave some space around the piece

        if (playerID == 1) {
            g2.setColor(Color.BLACK);
        } else {
            g2.setColor(Color.WHITE);
        }

        g2.fillOval(x + padding, y + padding, size - 2 * padding, size - 2 * padding);
    }
}
