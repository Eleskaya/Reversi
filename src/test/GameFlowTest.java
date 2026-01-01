package test;

import model.Board;
import model.GameRules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameFlowTest {

    @Test
    void testHasValidMoves() {
        Board board = new Board();
        // Standard start: black has moves
        assertTrue(GameRules.hasValidMoves(board, 1), "Black should have moves at start");
    }

    @Test
    void testNoMoves() {
        Board board = new Board();
        // Clear board completely (Hack: cannot clear easily without a method,
        // fill the board with all black)
        for (int r=0; r<8; r++) {
            for (int c=0; c<8; c++) {
                board.setPiece(r, c, 1);
            }
        }
        // Now white should have no moves
        assertFalse(GameRules.hasValidMoves(board, 2), "Black should have no moves on full board");
    }
}
