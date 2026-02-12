package ui;

import model.SimpleCpu;
import model.Board;
import model.GameRules;
import model.GameSettings;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BoardPanel extends JPanel {

    // --- CONSTANTS ---
    private static final int FRAME_SIZE = 30; // width of the decorative border

    // --- FIELDS ---
    private final Board board;
    private final ScoreBoardPanel scorePanel;

    private int currentPlayer = Board.BLACK; // Start with black
    private Point lastMove = null;           // To highlight the most recent move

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
     * Helper to determine if the current turn belongs to the CPU.
     * This fixes the bug where switching P1 color broke the turn logic.
     */
    private boolean isCpuTurn() {
        GameSettings s = GameSettings.getInstance();
        if (s.gameType != GameSettings.GameType.PVE) {
            return false; // PVP means no CPU
        }

        // 1. Determine  which color represents the human (player 1)
        int humanColor = (s.player1Color == GameSettings.PlayerColor.BLACK) ? Board.BLACK : Board.WHITE;

        // 2. If color player is not human, it must be CPU
        return currentPlayer != humanColor;
    }
    /**
     * Handles the user interaction cycle.
     */
    private void handleInput(int x, int y) {
        // 1. Block input if it's CPU turn
        if (isCpuTurn()) {
            return; // Ignore clicks while CPU is thinking
        }

        // 2. Calculate board geometry
        int w = getWidth();
        int h = getHeight();
        int boardSize = Math.min(w, h) - (FRAME_SIZE * 2);

        int startX = (w - boardSize) / 2; // CENTER HORIZONTALLY
        int startY = (h - boardSize) / 2; // CENTER VERTICALLY
        int cellSize = boardSize / Board.ROWS;

        // 3. Check bounds
        if (x < startX || x > startX + boardSize || y < startY || y > startY + boardSize) {
            return; // Clicked on the frame or outside
        }

        // 4. Convert pixel -> grid coordinates
        int col = (x - startX) / cellSize;
        int row = (y - startY) / cellSize;

        // 5. Game logic
        if (GameRules.isValidMove(board, row, col, currentPlayer)) {
            // Execute move
            GameRules.processMove(board, row, col, currentPlayer);
            lastMove = new Point(row, col);

            // Handle turn switching
            changeTurn();
        } else {
            // Invalid move feedback
            Toolkit.getDefaultToolkit().beep();
        }
    }

    /**
     * The drawing engine.
     * This method is called automatically by Swing whenever the window is resized or repainted.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBoard(g2);
    }

    private void drawBoard(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();

        // 1. Calculate geometry
        int boardSize = Math.min(w, h) - (FRAME_SIZE * 2);
        int startX = (w - boardSize) / 2;
        int startY = (h - boardSize) / 2;
        int cellSize = boardSize / Board.ROWS;

        // 2. Draw frame and coordinates
        drawFrame(g2, startX - FRAME_SIZE, startY - FRAME_SIZE, boardSize + (FRAME_SIZE*2), boardSize + (FRAME_SIZE*2));
        drawCoordinates(g2, startX, startY, cellSize, boardSize);

        // 3. Draw board background
        Shape oldClip = g2.getClip();
        g2.setClip(startX, startY, boardSize, boardSize); // Clip to inner board area

        Color[] theme = GameSettings.getInstance().getThemeColors();
        GradientPaint gp = new GradientPaint(startX, startY, theme[0], startX, startX + boardSize, theme[1]);
        g2.setPaint(gp);
        g2.fillRect(startX, startY, boardSize, boardSize);

        // 4. Draw grid, pieces and highlights
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int x = startX + c * cellSize;
                int y = startY + r * cellSize;

                // A. Grid lines
                g2.setColor(UIConstants.GRID_LINE); // Semi-transparent black
                g2.drawRect(x, y, cellSize, cellSize);

                // B. Star points (Reversi standard dots)
                if ((r == 1 || r == 5) && (c == 1 || c == 5)) {
                    g2.setColor(UIConstants.STAR_POINTS);
                    g2.fillOval(x + cellSize - 4, y + cellSize - 4, 8, 8);
                }

                // C. Highlight last move
                if (lastMove != null && lastMove.x == r && lastMove.y == c) {
                    g2.setColor(UIConstants.HIGHLIGHT_LAST_MOVE);
                    g2.fillRect(x, y, cellSize, cellSize);

                    g2.setColor(UIConstants.HIGHLIGHT_BORDER);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(x+1, y+1, cellSize-2, cellSize-2);
                }

                // D. Pieces
                int piece = board.getPiece(r, c);

                if (piece != Board.EMPTY) {
                    drawPiece(g2, x, y, cellSize, piece);
                } else {
                    // Check for ghost piece (valid move hint)
                    // Only show hints if it is NOT the CPU's turn

                    if (!isCpuTurn() && GameRules.isValidMove(board, r, c, currentPlayer)) {
                        //Color p1Color = (GameSettings.getInstance().player1Color == GameSettings.PlayerColor.BLACK) ? Color.BLACK : Color.WHITE;
                        //Color p2Color = (p1Color == Color.BLACK) ? Color.WHITE : Color.BLACK;
                        Color ghostColor = (currentPlayer == Board.BLACK) ? Color.BLACK : Color.WHITE;

                        drawGhostPiece(g2, x, y, cellSize, ghostColor);
                    }
                }
            }
        }
        g2.setClip(oldClip); // Restore full drawing area
    }

    private void drawGhostPiece(
            Graphics2D g2,
            int x,
            int y,
            int size,
            Color baseColor) {

        int padding = size / 3;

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
            int pieceID) {

        int padding = size / 8;
        int discSize = size - 2 * padding;

        // FIX: absolute rendering.
        // If the board says BLACK, draw BLACK. If WHITE, draw WHITE.
        //GameSettings settings = GameSettings.getInstance();
        //Color p1Color = (settings.player1Color == GameSettings.PlayerColor.BLACK) ? Color.BLACK : Color.WHITE;
        //Color p2Color = (p1Color == Color.BLACK) ? Color.WHITE : Color.BLACK;

        Color color = (pieceID == Board.BLACK) ? Color.BLACK : Color.WHITE;

        DiscRenderer.drawDisc(g2, x + padding, y + padding, discSize, color);
    }

    private void handleGameOver() {
        int blackCount = board.getPieceCount(Board.BLACK);
        int whiteCount = board.getPieceCount(Board.WHITE);

        JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        GameSettings s = GameSettings.getInstance();

        String p1Name = "Player 1";
        String p2Name = (s.gameType == GameSettings.GameType.PVE) ? "CPU" : "Player 2";

        new GameOverDialog(
                topFrame,
                blackCount,
                whiteCount,
                p1Name,
                p2Name,
                this::resetGame
        ).setVisible(true);
    }

    private void changeTurn() {
        // 1. Force repaint to show the latest move
        updateGameState();

        // 2. Delay logic check slightly to let UI finish rendering
        Timer turnTimer = new Timer(150, e -> executeTurnLogic());
        turnTimer.setRepeats(false);
        turnTimer.start();
    }

    private void executeTurnLogic() {
        int nextPlayer = (currentPlayer == Board.BLACK) ? Board.WHITE : Board.BLACK;

        if (GameRules.hasValidMoves(board, nextPlayer)) {
            // Normal turn switch
            currentPlayer = nextPlayer;

            // Trigger CPU if needed
            if(isCpuTurn()) {
                Timer timer = new Timer(1000, e -> performCpuMove());
                timer.setRepeats(false);
                timer.start();
            }
        } else {
            //Next player has no moves (pass or game over)
            handlePassOrGameOver(nextPlayer);
        }
        repaint();
    }

    private void handlePassOrGameOver(int nextPlayer) {
        if (GameRules.hasValidMoves(board, currentPlayer)) {
            // Opponent passes, control returns to current player
            String playerColor = (nextPlayer == Board.BLACK) ? "Black" : "White";
            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);

            new PassTurnDialog(
                    topFrame,
                    "Pass turn",
                    playerColor + " has no valid moves"
            ).setVisible(true);

            // Handle CPU "pass" edge case (if CPU passed, it's human's turn.
            // If human passes, it's CPU's turn).
            if (isCpuTurn()) {
                Timer retryTimer = new Timer(1000, e -> performCpuMove());
                retryTimer.setRepeats(false);
                retryTimer.start();
            }

        } else {
            // Neither player has moves -> Game Over.
            handleGameOver();
        }
    }

    private void performCpuMove() {
        SimpleCpu cpu = new SimpleCpu();
        Point bestMove = cpu.getBestMove(board, currentPlayer);

        if (bestMove != null) {
            GameRules.processMove(board, bestMove.x, bestMove.y, currentPlayer);
            lastMove = new Point(bestMove.x, bestMove.y);

            Toolkit.getDefaultToolkit().beep();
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

       GameSettings.BoardStyle style = GameSettings.getInstance().currentStyle;

        if (style == GameSettings.BoardStyle.MODERN_METAL) {
            drawThemedFrame(g2, x, y, w, h,
                    UIConstants.METAL_LIGHT,
                    UIConstants.METAL_DARK,
                    UIConstants.METAL_BORDER,
                    UIConstants.METAL_INNER_SHADOW);
        } else {
            drawThemedFrame(g2, x, y, w, h,
                    UIConstants.WOOD_LIGHT,
                    UIConstants.WOOD_DARK,
                    UIConstants.WOOD_BORDER,
                    UIConstants.WOOD_INNER_SHADOW);
        }
    }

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

        // 2. Outer border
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

        GameSettings.BoardStyle style = GameSettings.getInstance().currentStyle;

        if (style == GameSettings.BoardStyle.MODERN_METAL) {
            g2.setColor(UIConstants.METAL_TEXT);
        } else {
            g2.setColor(UIConstants.WOOD_TEXT);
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
            scorePanel.updateScores(
                    board.getPieceCount(Board.BLACK),
                    board.getPieceCount(Board.WHITE)
            );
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

        // FIX: if the CPU is black (because P1 chose white), the CPU must move first
        if (isCpuTurn()) {
            Timer timer = new Timer(1000, e -> performCpuMove());
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * Checks if a game is currently in progress (more than 4 pieces on board)
     */
    public boolean isGameInProgress() {
        return (board.getPieceCount(Board.BLACK) + board.getPieceCount(Board.WHITE)) > 4;
    }
}
