package edu.austral.dissis.chess.engine

import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.classic.ClassicGameFactory
import edu.austral.dissis.chess.engine.game.MoveResult
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Valid
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DiagonalCheckTest {

    @Test
    fun `king should not be able to move diagonally backwards when still threatened by diagonal attacking piece`() {
        // Create a custom game scenario where:
        // - White king is at e4
        // - Black queen is at a8 (threatening the king diagonally)
        // - King tries to move to d3 (diagonally backwards) but would still be in check
        
        val gameFactory = ClassicGameFactory()
        var game = gameFactory.newGame()
        
        // Clear the board and set up our specific scenario
        // First, let's move pieces out of the way to create our test scenario
        
        // Move white king to e4 (multiple moves)
        game = game.move(Position(4, 1), Position(4, 2)).game // e2 to e3 (pawn)
        game = game.move(Position(3, 7), Position(3, 6)).game // d8 to d7 (black pawn)
        game = game.move(Position(4, 0), Position(4, 1)).game // king e1 to e2
        game = game.move(Position(3, 6), Position(3, 5)).game // d7 to d6
        game = game.move(Position(4, 1), Position(4, 2)).game // king e2 to e3
        game = game.move(Position(3, 5), Position(3, 4)).game // d6 to d5
        game = game.move(Position(4, 2), Position(4, 3)).game // king e3 to e4
        
        // Move black queen to a8 position that threatens e4 diagonally
        game = game.move(Position(3, 7), Position(0, 7)).game // queen d8 to a8
        
        // Now the white king at e4 is threatened by black queen at a8 on the diagonal
        // Try to move king to d3 (diagonally backwards) - this should fail because
        // the king would still be in check from the queen on the same diagonal
        
        val moveResult = game.move(Position(4, 3), Position(3, 2)) // e4 to d3
        
        // This move should be invalid because the king would still be in check
        assertTrue(moveResult.result is Failure, "King should not be able to move to d3 as it would still be in check")
        assertEquals("It's in check!", (moveResult.result as Failure).reason)
    }
    
    @Test
    fun `king should not be able to move diagonally when threatened by bishop on same diagonal`() {
        // Similar test but with a bishop instead of queen
        val gameFactory = ClassicGameFactory()
        var game = gameFactory.newGame()
        
        // Set up scenario where black bishop threatens white king diagonally
        // and king tries to move diagonally but would still be in check
        
        // Move white king to e4
        game = game.move(Position(4, 1), Position(4, 2)).game // e2 to e3 (pawn)
        game = game.move(Position(5, 7), Position(2, 4)).game // black bishop f8 to c5
        game = game.move(Position(4, 0), Position(4, 1)).game // king e1 to e2
        game = game.move(Position(2, 4), Position(1, 3)).game // bishop c5 to b4
        game = game.move(Position(4, 1), Position(4, 2)).game // king e2 to e3
        game = game.move(Position(1, 3), Position(0, 2)).game // bishop b4 to a3
        game = game.move(Position(4, 2), Position(4, 3)).game // king e3 to e4
        
        // Now black bishop at a3 threatens white king at e4 diagonally
        // Try to move king to d3 or f5 - should fail if still on the diagonal line of attack
        
        val moveResult1 = game.move(Position(4, 3), Position(3, 2)) // e4 to d3
        assertTrue(moveResult1.result is Failure, "King should not be able to move to d3 as it would still be in check from bishop")
        
        val moveResult2 = game.move(Position(4, 3), Position(5, 4)) // e4 to f5
        assertTrue(moveResult2.result is Failure, "King should not be able to move to f5 as it would still be in check from bishop")
    }
}
