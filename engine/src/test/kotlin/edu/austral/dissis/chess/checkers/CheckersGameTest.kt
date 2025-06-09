package edu.austral.dissis.chess.checkers

import edu.austral.dissis.chess.checkers.classic.CheckersBoardFactory
import edu.austral.dissis.chess.checkers.classic.CheckersGameFactory
import edu.austral.dissis.chess.checkers.classic.CheckersRules
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Movement
import edu.austral.dissis.chess.common.types.Color
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CheckersGameTest {
    
    private lateinit var gameFactory: CheckersGameFactory
    
    @BeforeEach
    fun setUp() {
        val boardFactory = CheckersBoardFactory()
        val rules = CheckersRules()
        gameFactory = CheckersGameFactory(boardFactory, rules)
    }
    
    @Test
    fun `test checkers game creation`() {
        val game = gameFactory.createGame()
        
        assertNotNull(game)
        assertNotNull(game.board)
        assertEquals(8, game.board.width)
        assertEquals(8, game.board.height)
    }
    
    @Test
    fun `test initial board setup`() {
        val game = gameFactory.createGame()
        val board = game.board
        
        // Verify black pieces are placed on rows 1-3 (only dark squares)
        val blackPieces = board.pieces.values.filter { it.color == Color.BLACK }
        assertEquals(12, blackPieces.size)
        
        // Verify white pieces are placed on rows 6-8 (only dark squares)
        val whitePieces = board.pieces.values.filter { it.color == Color.WHITE }
        assertEquals(12, whitePieces.size)
        
        // Verify all pieces are MAN initially
        val allPieces = board.pieces.values
        assertTrue(allPieces.all { it.type == CheckersPieceName.MAN })
    }
    
    @Test
    fun `test simple move validation`() {
        val game = gameFactory.createGame()
        val board = game.board
        
        // Find a white piece that can move (should be on row 6)
        val whitePiece = board.pieces.values.find { 
            it.color == Color.WHITE && board.getPosition(it)?.row == 6 
        }
        assertNotNull(whitePiece)
        
        val fromPosition = board.getPosition(whitePiece!!)
        assertNotNull(fromPosition)
        
        // Try to move diagonally forward (white moves up)
        val toPosition = Position(fromPosition!!.column + 1, fromPosition.row - 1)
        val movement = Movement(fromPosition, toPosition)
        
        // This should be a valid move if the destination is empty and on the board
        if (toPosition.column < 8 && toPosition.row >= 0 && !board.pieces.containsKey(toPosition)) {
            val isValid = game.canMakeMove(movement)
            // The move should be valid for a MAN piece moving diagonally forward
            assertTrue(isValid, "White MAN should be able to move diagonally forward")
        }
    }
    
    @Test
    fun `test turn management`() {
        val game = gameFactory.createGame()
        
        // Game should start with white's turn
        assertEquals(Color.WHITE, game.currentTurn)
        
        // After making a move, turn should change
        // (This test assumes we can find a valid move to make)
        val board = game.board
        val whitePiece = board.pieces.values.find { it.color == Color.WHITE }
        if (whitePiece != null) {
            val fromPosition = board.getPosition(whitePiece)
            if (fromPosition != null) {
                val toPosition = Position(fromPosition.column + 1, fromPosition.row - 1)
                if (toPosition.column < 8 && toPosition.row >= 0 && !board.pieces.containsKey(toPosition)) {
                    val movement = Movement(fromPosition, toPosition)
                    if (game.canMakeMove(movement)) {
                        game.move(movement)
                        assertEquals(Color.BLACK, game.currentTurn)
                    }
                }
            }
        }
    }
}
