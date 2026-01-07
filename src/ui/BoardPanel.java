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
    private int currentPlayer = Board.BLACK; // start with black
    private final ScoreBoardPanel scorePanel;
    private Point lastMove = null; // Store the row and col of the last placed piece

    // UI Constants
    private static final int FRAME_SIZE = 30; // width of the wooden border

    public BoardPanel(Board board, ScoreBoardPanel scorePanel) {
        this.board = board;
        this.scorePanel = scorePanel;
        setBackground(UIConstants.BG_COLOR);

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
        // Block input if it's cpu turn
        boolean isPvE = GameSettings.getInstance().gameType == GameSettings.GameType.PVE;
        if (isPvE && currentPlayer == Board.WHITE) {
            return; // ignore clicks while cpu is thinking
        }
        // 1. Calculate actual board area (inside the frame)
        int w = getWidth();
        int h = getHeight();
        int boardSize = Math.min(w, h) - (FRAME_SIZE * 2);
        int startX = (w - boardSize) / 2; // CENTER HORIZONTALLY
        int startY = (h - boardSize) / 2; // CENTER VERTICALLY
        int cellSize = boardSize / Board.ROWS;

        // 2. Check if click is inside the board
        if (x < startX || x > startX + boardSize || y < startY || y > startY + boardSize) {
            return; // clicked on the wooden frame. Ignore
        }

        // 3. Convert pixel -> grid coordinates
        int col = (x - startX) / cellSize;
        int row = (y - startY) / cellSize;

        // 4. Game logic check
        if (GameRules.isValidMove(board, row, col, currentPlayer)) {

            // A. Execute move (place and flip)
            GameRules.processMove(board, row, col, currentPlayer);

            lastMove = new Point(row, col); // remember grid coordinates

            // B. Handle turn switching (Pass/game over)
            changeTurn();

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
        int boardSize = Math.min(w, h) - (FRAME_SIZE * 2);

        // Centering logic: calculate offsets to keep board in the middle
        int startX = (w - boardSize) / 2;
        int startY = (h - boardSize) / 2;

        // 2. Draw wooden frame and coordinates
        drawFrame(g2, startX - FRAME_SIZE, startY - FRAME_SIZE, boardSize + (FRAME_SIZE*2), boardSize + (FRAME_SIZE*2));

        int cellSize = boardSize / Board.ROWS;
        drawCoordinates(g2, startX, startY, cellSize, boardSize);

        // 3. Draw board background
        // Clip graphics so as not to draw over the frame
        Shape oldClip = g2.getClip();
        g2.setClip(startX, startY, boardSize, boardSize);

        Color[] theme = GameSettings.getInstance().getThemeColors();
        GradientPaint gp = new GradientPaint(startX, startY, theme[0], startX, startX + boardSize, theme[1]);
        g2.setPaint(gp);
        g2.fillRect(startX, startY, boardSize, boardSize);

        // 4. Loop through every cell to draw grid lines and pieces
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                // Calculate pixel coordinates for this cell
                int x = startX + c * cellSize;
                int y = startY + r * cellSize;

                // Draw grid lines
                g2.setColor(UIConstants.GRID_LINE); // Semi-transparent black
                g2.drawRect(x, y, cellSize, cellSize);

                // Star points (Reversi standard dots)
                if ((r == 1 || r == 5) && (c == 1 || c == 5)) {
                    g2.setColor(UIConstants.STAR_POINTS);
                    g2.fillOval(x + cellSize - 4, y + cellSize - 4, 8, 8);
                }

                // Highlight last move
                if (lastMove != null && lastMove.x == r && lastMove.y == c) {
                    // Draw a semi-transparent red/dark square
                    g2.setColor(UIConstants.HIGHLIGHT_LAST_MOVE);
                    g2.fillRect(x, y, cellSize, cellSize);

                    // Border to make it pop
                    g2.setColor(UIConstants.HIGHLIGHT_BORDER);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(x+1, y+1, cellSize-2, cellSize-2);
                }

                // Draw piece
                int piece = board.getPiece(r, c);
                if (piece != Board.EMPTY) {
                    drawPiece(g2, x, y, cellSize, piece);
                }
                else {
                    // If the cell is empty, check if it's a valid move (Ghost piece)

                    // Logic: show hints if it's PvP or if it's human's turn in PvE.
                    // Typically hints for cpu are not shown
                    boolean isHumanTurn = (GameSettings.getInstance().gameType == GameSettings.GameType.PVP) || (currentPlayer == Board.BLACK);

                    if (isHumanTurn && GameRules.isValidMove(board, r, c, currentPlayer)) {
                        GameSettings settings = GameSettings.getInstance();
                        Color p1Color = (settings.player1Color == GameSettings.PlayerColor.BLACK) ? Color.BLACK : Color.WHITE;
                        Color p2Color = (p1Color == Color.BLACK) ? Color.WHITE : Color.BLACK;

                        // Pick the color of whoever is currently playing
                        Color ghostColor = (currentPlayer == 1) ? p1Color : p2Color;

                        // Pass it to the method
                        drawGhostPiece(g2, x, y, cellSize, ghostColor);
                    }
                }
            }
            g2.setClip(oldClip); // Restore clip to draw outside if needed
        }
    }

    private void drawGhostPiece(
            Graphics2D g2,
            int x,
            int y,
            int size,
            Color baseColor) {

        int padding = size / 3; // smaller than a real piece

        // Create a transparent version of the player's color
        int r = baseColor.getRed();
        int g = baseColor.getGreen();
        int b = baseColor.getBlue();

        // Fill with low opacity
        g2.setColor(new Color(r, g, b, 50));
        g2.fillOval(x + padding, y + padding, size - 2 * padding, size - 2 * padding);

        // Outline with higher opacity so it's visible on dark backgrounds
        g2.setColor(new Color(r,g,b,150));
        g2.setStroke(new BasicStroke(1f));
        g2.fillOval(x + padding, y + padding, size - 2 * padding, size - 2 * padding);
    }

    private void drawPiece(
            Graphics2D g2,
            int x,
            int y,
            int size,
            int playerID) {

        int padding = size / 8; // Leave some space around the piece
        int discSize = size - 2 * padding;

        // 1. Get settings
        GameSettings settings = GameSettings.getInstance();

        // 2. Determine colors dynamically
        Color p1Color = (settings.player1Color == GameSettings.PlayerColor.BLACK) ? Color.BLACK : Color.WHITE;
        Color p2Color = (p1Color == Color.BLACK) ? Color.WHITE : Color.BLACK;

        // 3. Select color based on player ID
        Color color = (playerID == 1) ? p1Color : p2Color;

        // Use new 3D renderer
        DiscRenderer.drawDisc(g2, x + padding, y + padding, discSize, color);
    }

    private void handleGameOver() {
        int blackCount = board.getPieceCount(Board.BLACK);
        int whiteCount = board.getPieceCount(Board.WHITE);

        // Find the parent window to center the dialog
        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);

        // Dynamic naming logic
        GameSettings s = GameSettings.getInstance();
        String p1Name = "Player 1";
        String p2Name = (s.gameType == GameSettings.GameType.PVE) ? "CPU" : "Player 2";

        // Create and show the custom dialog
        GameOverDialog dialog = new GameOverDialog(
                topFrame,
                blackCount,
                whiteCount,
                p1Name,
                p2Name,
                this::resetGame // the rematch action
        );

        dialog.setVisible(true);
    }

    private void changeTurn() {
        // 1. Force a repaint immediately so the user sees the move just made
        updateGameState();

        // 2. Delay the logic check slightly to allow the UI to finish rendering
        Timer turnTimer = new Timer(150, e -> executeTurnLogic());
        turnTimer.setRepeats(false);
        turnTimer.start();
    }

    // New helper method containing the actual rules logic
    private void executeTurnLogic() {
        // 1. Try to switch to the other player
        int nextPlayer = (currentPlayer == Board.BLACK) ? Board.WHITE : Board.BLACK;

        if (GameRules.hasValidMoves(board, nextPlayer)) {
            // Next player can play
            currentPlayer = nextPlayer;

            // trigger CPU if needed
            boolean isPvE = GameSettings.getInstance().gameType == GameSettings.GameType.PVE;

            if(isPvE && currentPlayer == Board.WHITE) {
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
                String playerColor = (nextPlayer == Board.BLACK) ? "Black" : "White";

                // Find the parent window to center the custom dialog
                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);

                PassTurnDialog dialog = new PassTurnDialog(
                        topFrame,
                        "Pass turn",
                        playerColor + " has no valid moves"
                );
                dialog.setVisible(true);
                
                // Control stays with current player.
                // IMPORTANT: in PvE if CPU (P2) has no moves, control comes back to Human (P1).
                // If human (P1) has no moves, control goes back to CPU (P2).

                // If we are in PvE, and it was the human's turn (P1), and P2 had no moves,
                // it remains P1's turn. We don't need to do anything.

                // BUT, if it was CPU's turn (P2) and human (P1) has no moves,
                // must trigger CPU again.
                boolean isPvE = GameSettings.getInstance().gameType == GameSettings.GameType.PVE;
                if (isPvE && currentPlayer == Board.WHITE) {
                    Timer retryTimer = new Timer(1000, e -> performCpuMove());
                    retryTimer.setRepeats(false);
                    retryTimer.start();
                }

            } else {
                // no -> NEITHER player has moves. Game Over.
                handleGameOver();
            }
        }
        // Final UI update to reflect whose turn it is
        repaint();
    }

    private void performCpuMove() {
        // Instantiate the CPU logic
        SimpleCpu cpu = new SimpleCpu();
        Point bestMove = cpu.getBestMove(board, currentPlayer);

        if (bestMove != null) {
            // Execute the move found by the CPU
            GameRules.processMove(board, bestMove.x, bestMove.y, currentPlayer);

            lastMove = new Point(bestMove.x, bestMove.y);

            // Audio feedback
            Toolkit.getDefaultToolkit().beep();

            // Switch turn back to the human
            changeTurn();
            repaint();
        }
    }

    private void drawFrame(
            Graphics2D g2,
            int x,
            int y,
            int w,
            int h) {

        // 1. Check the style setting
       GameSettings.BoardStyle style = GameSettings.getInstance().currentStyle;

        if (style == GameSettings.BoardStyle.MODERN_METAL) {

            // --- MODERN METAL STYLE ---
            drawThemedFrame(g2, x, y, w, h,
                    UIConstants.METAL_LIGHT,
                    UIConstants.METAL_DARK,
                    UIConstants.METAL_BORDER,
                    UIConstants.METAL_INNER_SHADOW
            );
        } else {

            // --- CLASSIC WOODEN STYLE ---
            drawThemedFrame(g2, x, y, w, h,
                    UIConstants.WOOD_LIGHT,
                    UIConstants.WOOD_DARK,
                    UIConstants.WOOD_BORDER,
                    UIConstants.WOOD_INNER_SHADOW
            );
        }
    }

    /**
     * Helper method to draw a themed frame
     */
    private void drawThemedFrame(
            Graphics2D g2,
            int x,
            int y,
            int w,
            int h,
            Color gradLight,
            Color gradDark,
            Color outerBorder,
            Color innerShadow) {

        // 1. Background gradient
        GradientPaint framePaint = new GradientPaint(x, y, gradLight, x+w, y+h, gradDark);
        g2.setPaint(framePaint);
        g2.fillRect(x, y, w, h);

        // 2. Outer border/highlight
        g2.setColor(outerBorder);
        g2.drawRect(x, y, w, h);

        // 3. Inner shadow
        g2.setColor(innerShadow);
        g2.drawRect(x + FRAME_SIZE, y + FRAME_SIZE, w - (FRAME_SIZE * 2), h - (FRAME_SIZE * 2));

    }
    private void drawCoordinates(
            Graphics2D g2,
            int startX,
            int startY,
            int cellSize,
            int boardSize) {

        // 1. Choose text color based on style
        GameSettings.BoardStyle style = GameSettings.getInstance().currentStyle;

        if (style == GameSettings.BoardStyle.MODERN_METAL) {
            g2.setColor(UIConstants.METAL_TEXT); // Silver/white text
        } else {
            g2.setColor(UIConstants.WOOD_TEXT); // Gold text
        }
        g2.setFont(UIConstants.COORDINATES_FONT);
        FontMetrics fm = g2.getFontMetrics();

        char[] letters = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'};

        for (int i=0; i<8; i++) {
            // Draw letters (top/bottom)
            String l = String.valueOf(letters[i]);
            int lx = startX + (i * cellSize) + (cellSize - fm.stringWidth(l)) / 2;
            int lyTop = startY - 10;
            int lyBot = startY + boardSize + 20;

            g2.drawString(l, lx, lyTop);
            g2.drawString(l, lx, lyBot);

            // Draw numbers (left/right)
            String n = String.valueOf(i + 1 );
            int ny = startY + (i * cellSize) + (cellSize + fm.getAscent()) / 2 - 5;
            int nxLeft = startX - 20;
            int nxRight = startX + boardSize + 10;

            g2.drawString(n, nxLeft, ny);
            g2.drawString(n, nxRight, ny);
        }
    }

    private void updateGameState() {
        if (scorePanel != null) {
            scorePanel.updateScores(board.getPieceCount(Board.BLACK), board.getPieceCount(Board.WHITE));
        }
        repaint();
    }

    /**
     * Resets the game state and switches to the game view.
     * Called when "New game" is clicked or settings change.
     */
    public void resetGame() {
        board.reset();
        currentPlayer = Board.BLACK;
        lastMove = null;
        updateGameState();
    }
}
