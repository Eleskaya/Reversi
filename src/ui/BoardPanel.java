package ui;

import model.SimpleCpu;
import model.Board;
import model.GameRules;
import model.GameSettings; // To access Singleton settings
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter; // Import mouse handling
import java.awt.event.MouseEvent;

public class BoardPanel extends JPanel {
    private final Board board;
    private int currentPlayer = 1; // 1=black, 2=white (start with black)
    private InfoPanel infoPanel;

    public BoardPanel(Board board, InfoPanel infoPanel) { // <--- new parameter
        this.board = board;
        this.infoPanel = infoPanel; // <--- save it
        // Set a default background (behind the board)
        setBackground(UIConstants.PANEL_COLOR);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleInput(e.getX(), e.getY());
            }
        });
    }

    /**
     * Handles the user interaction cycle.
     */
    private void handleInput(int x, int y) {
        // 1. Calculate cell size
        int w = getWidth();
        int h = getHeight();
        int cellSize = Math.min(w, h) / Board.ROWS;
        int xOffset = (w - (cellSize * Board.COLS))/ 2;
        int yOffset = (h - (cellSize * Board.ROWS))/ 2;

        // 2. Convert pixel -> grid coordinates
        // Subtract offset first, then divide by size
        int col = (x - xOffset) / cellSize;
        int row = (y - yOffset) / cellSize;

        // 3. Game logic check
        if (GameRules.isValidMove(board, row, col, currentPlayer)) {

            // A. Execute move (place and flip)
            GameRules.processMove(board, row, col, currentPlayer);

            // B. Handle turn switching (Pass/game over)
            changeTurn();

            // Note: removed the repaint() and infoPanel update here because changeTurn()
            // now handles them

            // Note: removed also debugging lines for now.
        } else {
            // Provide feedback (beep)
            Toolkit.getDefaultToolkit().beep();
        }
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
                // --- NEW CODE STARTS HERE ---
                else {
                    // If the cell is empty, check if it's a valid move (Ghost piece)

                    // Logic: show hints if it's PvP or if it's human's turn in PvE.
                    // Typically hints for cpu are not shown
                    boolean isHumanTurn = (GameSettings.getInstance().gameType == GameSettings.GameType.PVP) || (currentPlayer == 1);

                    if (isHumanTurn && GameRules.isValidMove(board, r, c, currentPlayer)) {
                        drawGhostPiece(g2, x, y, cellSize);
                    }
                }
                // --- NEW CODE ENDS HERE ---
            }
        }
    }

    // --- NEW HELPER METHOD ---
    private void drawGhostPiece(Graphics2D g2, int x, int y, int size) {
        int padding = size / 3; // smaller than a real piece
        g2.setColor(new Color(255, 255, 255, 100)); // Semi-transparent white
        g2.fillOval(x + padding, y + padding, size - 2 * padding, size - 2 * padding);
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

    private void handleGameOver() {
        int black = board.getPieceCount(1);
        int white = board.getPieceCount(2);
        String winner;
        if (black > white) winner = "Black wins!";
        else if (black < white) winner = "White wins!";
        else winner = "Draw!";

        String message = String.format("Game Over!\nBlack: %d, White: %d\n\n%s", black, white, winner);
        JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }

    private void changeTurn() {
        // 1. Try to switch to the other player
        int nextPlayer = (currentPlayer == 1) ? 2 : 1;

        if (GameRules.hasValidMoves(board, nextPlayer)) {
            // Next player can play
            currentPlayer = nextPlayer;

            // --- NEW: Trigger CPU if it is white's turn ---
            // (Assuming player 2 is always the computer for now)
            if(currentPlayer == 2) {
                // Use a Timer to create a small delay
                Timer timer = new Timer(1000, e -> performCpuMove());
                timer.setRepeats(false);
                timer.start();
            }
        } else {
            // Edge case: next player has no moves
            // Check if the original player has moves
            if (GameRules.hasValidMoves(board, currentPlayer)) {
                // yes -> pass turn back to original
                String playerColor = (nextPlayer == 1) ? "Black" : "White";
                JOptionPane.showMessageDialog(this,
                        playerColor + "has no valid moves! Passing turn.",
                        "Pass turn", JOptionPane.WARNING_MESSAGE);
                // 'currentPlayer' does not change, so it stays with the one who just moved.
            } else {
                // no -> NEITHER player has moves. Game Over.
                handleGameOver();
                return; // Stop updating
            }
        }

        // Upate UI
        if (infoPanel != null) {
            infoPanel.updateInfo(board.getPieceCount(1), board.getPieceCount(2), currentPlayer);
        }
        repaint();
    }

    private void performCpuMove() {
        // Instantiate the CPU logic
        SimpleCpu cpu = new SimpleCpu();
        Point bestMove = cpu.getBestMove(board, currentPlayer);

        if (bestMove != null) {
            // Execute the move found by the CPU
            GameRules.processMove(board, bestMove.x, bestMove.y, currentPlayer);

            // Audio feedback
            Toolkit.getDefaultToolkit().beep();

            // Switch turn back to the human
            changeTurn();
            repaint();
        }
    }
}
