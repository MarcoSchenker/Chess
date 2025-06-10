package edu.austral.dissis.chess.checkers

import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.chess.ui.ClassicCheckersEngine
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CheckersEngineTest {

    @Test
    fun `test checkers engine initialization`() {
        val engine = ClassicCheckersEngine()
        val initialState = engine.init()
        
        // Check board size
        assertEquals(8, initialState.boardSize.rows)
        assertEquals(8, initialState.boardSize.columns)
        
        // Check initial player
        assertEquals(PlayerColor.WHITE, initialState.currentPlayer)
        
        // Check pieces count - should have 12 white and 12 black pieces
        val whitePieces = initialState.pieces.filter { it.color == PlayerColor.WHITE }
        val blackPieces = initialState.pieces.filter { it.color == PlayerColor.BLACK }
        
        assertEquals(12, whitePieces.size, "Should have 12 white pieces")
        assertEquals(12, blackPieces.size, "Should have 12 black pieces")
        
        // Check piece types - all should be pawns initially (representing MAN pieces)
        whitePieces.forEach { piece ->
            assertEquals("pawn", piece.pieceId, "White pieces should be represented as pawns")
        }
        blackPieces.forEach { piece ->
            assertEquals("pawn", piece.pieceId, "Black pieces should be represented as pawns")
        }
    }

    @Test
    fun `test basic checkers move through engine`() {
        val engine = ClassicCheckersEngine()
        
        // Make a basic move: white pawn from (6,1) to (5,2)
        val from = Position(6, 1)
        val to = Position(5, 2)
        val move = Move(from, to)
        
        val result = engine.applyMove(move)
        
        assertTrue(result is NewGameState, "Move should be successful")
        if (result is NewGameState) {
            // Check that turn switched to black
            assertEquals(PlayerColor.BLACK, result.currentPlayer)
            
            // Check that piece moved
            val pieceAtDestination = result.pieces.find { it.position.row == 5 && it.position.column == 2 }
            assertNotNull(pieceAtDestination, "Piece should be at destination")
            assertEquals(PlayerColor.WHITE, pieceAtDestination?.color)
            assertEquals("pawn", pieceAtDestination?.pieceId)
            
            // Check that original position is empty
            val pieceAtOrigin = result.pieces.find { it.position.row == 6 && it.position.column == 1 }
            assertNull(pieceAtOrigin, "Original position should be empty")
        }
    }

    @Test
    fun `test invalid checkers move through engine`() {
        val engine = ClassicCheckersEngine()
        
        // Try an invalid move: white pawn moving backward
        val from = Position(6, 1)
        val to = Position(7, 2)
        val move = Move(from, to)
        
        val result = engine.applyMove(move)
        
        assertTrue(result is InvalidMove, "Backward move should be invalid")
        if (result is InvalidMove) {
            assertTrue(result.reason.isNotEmpty(), "Should have error reason")
        }
    }

    @Test
    fun `test turn validation through engine`() {
        val engine = ClassicCheckersEngine()
        
        // Try to move black piece when it's white's turn
        val from = Position(3, 2)
        val to = Position(4, 3)
        val move = Move(from, to)
        
        val result = engine.applyMove(move)
        
        assertTrue(result is InvalidMove, "Moving opponent's piece should be invalid")
        if (result is InvalidMove) {
            assertTrue(result.reason.contains("current player") || result.reason.contains("turn"), 
                "Error should mention turn/player issue")
        }
    }

    @Test
    fun `test undo and redo functionality`() {
        val engine = ClassicCheckersEngine()
        
        // Make a move
        val from = Position(6, 1)
        val to = Position(5, 2)
        val move = Move(from, to)
        val moveResult = engine.applyMove(move)
        
        assertTrue(moveResult is NewGameState, "Move should be successful")
        
        // Undo the move
        val undoResult = engine.undo()
        assertTrue(undoResult is NewGameState, "Undo should be successful")
        
        // Check that we're back to initial state
        assertEquals(PlayerColor.WHITE, undoResult.currentPlayer)
        val undoState = undoResult.undoState
        assertFalse(undoState.canUndo, "Should not be able to undo further")
        assertTrue(undoState.canRedo, "Should be able to redo")
        
        // Redo the move
        val redoResult = engine.redo()
        assertTrue(redoResult is NewGameState, "Redo should be successful")
        
        // Check that move was redone
        assertEquals(PlayerColor.BLACK, redoResult.currentPlayer)
        val redoState = redoResult.undoState
        assertTrue(redoState.canUndo, "Should be able to undo again")
        assertFalse(redoState.canRedo, "Should not be able to redo further")
    }

    @Test
    fun `test multiple moves with turn alternation`() {
        val engine = ClassicCheckersEngine()
        
        // White move
        val whiteMove = Move(Position(6, 1), Position(5, 2))
        val whiteResult = engine.applyMove(whiteMove)
        assertTrue(whiteResult is NewGameState)
        assertEquals(PlayerColor.BLACK, (whiteResult as NewGameState).currentPlayer)
        
        // Black move
        val blackMove = Move(Position(3, 2), Position(4, 3))
        val blackResult = engine.applyMove(blackMove)
        assertTrue(blackResult is NewGameState)
        assertEquals(PlayerColor.WHITE, (blackResult as NewGameState).currentPlayer)
        
        // Another white move
        val whiteMove2 = Move(Position(6, 3), Position(5, 4))
        val whiteResult2 = engine.applyMove(whiteMove2)
        assertTrue(whiteResult2 is NewGameState)
        assertEquals(PlayerColor.BLACK, (whiteResult2 as NewGameState).currentPlayer)
    }

    @Test
    fun `test board representation shows pieces as pawns and queens`() {
        val engine = ClassicCheckersEngine()
        val board = engine.getBoard()
        
        // All initial pieces should be represented as pawns (MAN pieces)
        board.pieces.forEach { piece ->
            assertEquals("pawn", piece.pieceId, "All initial pieces should be pawns (representing MAN pieces)")
        }
        
        // We could test promotion here if we had a way to simulate it
        // For now, just verify the adapter mapping concept works
    }
}
