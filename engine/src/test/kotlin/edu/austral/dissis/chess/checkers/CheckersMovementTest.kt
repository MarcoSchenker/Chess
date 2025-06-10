package edu.austral.dissis.chess.checkers

import edu.austral.dissis.chess.checkers.classic.CheckersBoardFactory
import edu.austral.dissis.chess.checkers.classic.CheckersGameFactory
import edu.austral.dissis.chess.checkers.classic.CheckersRules
import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.common.game.result.NextMoveResult
import edu.austral.dissis.chess.common.game.result.SameMoveResult
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.types.PlayerColor
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class CheckersMovementTest {

    private val checkersRules = CheckersRules()
    private val checkersBoardFactory = CheckersBoardFactory()
    private val gameFactory = CheckersGameFactory(checkersBoardFactory, checkersRules)

    @Test
    fun `test basic diagonal move for white man`() {
        val game = gameFactory.createGame()
        
        // Move white man from (6,1) to (5,2) - basic diagonal move
        val from = Position(Column(1), Row(6))
        val to = Position(Column(2), Row(5))
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertTrue(result is NextMoveResult, "Move should be successful")
        if (result is NextMoveResult) {
            val newGame = result.newGameResult
            assertNull(newGame.board.getPieceAt(from), "Original position should be empty")
            assertNotNull(newGame.board.getPieceAt(to), "New position should have the piece")
            
            val movedPiece = newGame.board.getPieceAt(to)
            assertEquals(CheckersPieceName.MAN, movedPiece?.type)
            assertEquals(PlayerColor.WHITE, movedPiece?.color)
        }
    }

    @Test
    fun `test basic diagonal move for black man`() {
        var game = gameFactory.createGame()
        
        // First move white to switch turn
        val whiteMove = Movement(Position(Column(1), Row(6)), Position(Column(2), Row(5)), game.board)
        val whiteResult = game.move(whiteMove)
        assertTrue(whiteResult is NextMoveResult)
        game = (whiteResult as NextMoveResult).newGameResult
        
        // Now move black man from (3,2) to (4,3)
        val from = Position(Column(2), Row(3))
        val to = Position(Column(3), Row(4))
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertTrue(result is NextMoveResult, "Black move should be successful")
        if (result is NextMoveResult) {
            val newGame = result.newGameResult
            assertNull(newGame.board.getPieceAt(from), "Original position should be empty")
            assertNotNull(newGame.board.getPieceAt(to), "New position should have the piece")
            
            val movedPiece = newGame.board.getPieceAt(to)
            assertEquals(CheckersPieceName.MAN, movedPiece?.type)
            assertEquals(PlayerColor.BLACK, movedPiece?.color)
        }
    }

    @Test
    fun `test white man cannot move backward`() {
        val game = gameFactory.createGame()
        
        // Try to move white man backward from (6,1) to (7,2) - should fail
        val from = Position(Column(1), Row(6))
        val to = Position(Column(2), Row(7))
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertFalse(result is NextMoveResult, "White man should not be able to move backward")
    }

    @Test
    fun `test black man cannot move backward`() {
        var game = gameFactory.createGame()
        
        // First move white to switch turn
        val whiteMove = Movement(Position(Column(1), Row(6)), Position(Column(2), Row(5)), game.board)
        val whiteResult = game.move(whiteMove)
        assertTrue(whiteResult is NextMoveResult)
        game = (whiteResult as NextMoveResult).newGameResult
        
        // Try to move black man backward from (3,2) to (2,3) - should fail
        val from = Position(Column(2), Row(3))
        val to = Position(Column(3), Row(2))
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertFalse(result is NextMoveResult, "Black man should not be able to move backward")
    }

    @Test
    fun `test cannot move to occupied square`() {
        val game = gameFactory.createGame()
        
        // Try to move white man to a square occupied by another white piece
        val from = Position(Column(1), Row(6))
        val to = Position(Column(3), Row(6)) // This should have another white piece
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertFalse(result is NextMoveResult, "Cannot move to occupied square")
    }

    @Test
    fun `test cannot move non-diagonally`() {
        val game = gameFactory.createGame()
        
        // Try to move white man horizontally from (6,1) to (6,2) - should fail
        val from = Position(Column(1), Row(6))
        val to = Position(Column(2), Row(6))
        val movement = Movement(from, to, game.board)
        
        val result = game.move(movement)
        
        assertFalse(result is NextMoveResult, "Man can only move diagonally")
    }

    @Test
    fun `test turn alternation`() {
        var game = gameFactory.createGame()
        
        // White's turn initially
        assertEquals(PlayerColor.WHITE, game.getCurrentTurn())
        
        // White moves
        val whiteMove = Movement(Position(Column(1), Row(6)), Position(Column(2), Row(5)), game.board)
        val whiteResult = game.move(whiteMove)
        assertTrue(whiteResult is NextMoveResult)
        game = (whiteResult as NextMoveResult).newGameResult
        
        // Should be black's turn now
        assertEquals(PlayerColor.BLACK, game.getCurrentTurn())
        
        // Black moves
        val blackMove = Movement(Position(Column(2), Row(3)), Position(Column(3), Row(4)), game.board)
        val blackResult = game.move(blackMove)
        assertTrue(blackResult is NextMoveResult)
        game = (blackResult as NextMoveResult).newGameResult
        
        // Should be white's turn again
        assertEquals(PlayerColor.WHITE, game.getCurrentTurn())
    }

    @Test
    fun `test invalid turn`() {
        var game = gameFactory.createGame()
        
        // Try to move black piece when it's white's turn
        val blackMove = Movement(Position(Column(2), Row(3)), Position(Column(3), Row(4)), game.board)
        val result = game.move(blackMove)
        
        assertFalse(result is NextMoveResult, "Cannot move opponent's piece")
    }

    @Test
    fun `test piece exists on board initially`() {
        val game = gameFactory.createGame()
        
        // Check that pieces are placed correctly initially
        // White pieces should be on rows 6-8
        assertNotNull(game.board.getPieceAt(Position(Column(1), Row(6))))
        assertNotNull(game.board.getPieceAt(Position(Column(3), Row(6))))
        assertNotNull(game.board.getPieceAt(Position(Column(5), Row(6))))
        
        // Black pieces should be on rows 1-3
        assertNotNull(game.board.getPieceAt(Position(Column(2), Row(3))))
        assertNotNull(game.board.getPieceAt(Position(Column(4), Row(3))))
        assertNotNull(game.board.getPieceAt(Position(Column(6), Row(3))))
        
        // Empty squares should be empty
        assertNull(game.board.getPieceAt(Position(Column(1), Row(4))))
        assertNull(game.board.getPieceAt(Position(Column(2), Row(5))))
    }

    @Test
    fun `test all initial pieces are men`() {
        val game = gameFactory.createGame()
        
        // Check some white pieces
        val whitePiece1 = game.board.getPieceAt(Position(Column(1), Row(6)))
        assertEquals(CheckersPieceName.MAN, whitePiece1?.type)
        assertEquals(PlayerColor.WHITE, whitePiece1?.color)
        
        // Check some black pieces
        val blackPiece1 = game.board.getPieceAt(Position(Column(2), Row(3)))
        assertEquals(CheckersPieceName.MAN, blackPiece1?.type)
        assertEquals(PlayerColor.BLACK, blackPiece1?.color)
    }
}
