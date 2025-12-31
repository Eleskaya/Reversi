package test;

import model.Board;
import model.GameRules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {

    @Test
    void testOpeningMoves(){
        Board board = new Board();

        // Standard opening: black (1) can move at (2, 3) because it sandwiches white (2)
        // at (3, 3) against black at (4, 3)
        // Diagram: . . .
        //          . * W  <-- * is the move (2,3)
        //          . . B
        assertTrue(GameRules.isValidMove(board, 2 , 3, 1), "Black should be able to play at (2,3)");

        // Symmetry check
        assertTrue(GameRules.isValidMove(board, 3, 2, 1), "Black should be able to play at (3,2)");
    }

    @Test
    void testInvalidMoves() {
        Board board = new Board();

        // Cannot play on existing piece
        assertFalse(GameRules.isValidMove(board, 3, 3, 1), "Cannot play on occupied cell");

        // Cannot play in corner (no neighbors)
        assertFalse(GameRules.isValidMove(board, 0, 0, 1), "Cannot play in empty corner");
    }
}
