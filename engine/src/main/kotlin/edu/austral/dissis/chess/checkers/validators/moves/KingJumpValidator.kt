package edu.austral.dissis.chess.checkers.validators.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator

class KingJumpValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece to move")
        
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        
        // Must be diagonal
        if (kotlin.math.abs(colDiff) != kotlin.math.abs(rowDiff)) {
            return Failure("King must move diagonally")
        }
        
        val distance = kotlin.math.abs(colDiff)
        if (distance < 2) {
            return Valid() // Not a jump move, let other validators handle it
        }
        
        // Check path for exactly one enemy piece
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1
        
        var enemyPieceCount = 0
        var lastEnemyPosition: Position? = null
        
        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.chess.common.board.Column(checkCol),
                edu.austral.dissis.chess.common.board.Row(checkRow)
            )
            
            val pieceAtPosition = game.board.getPieceAt(checkPosition)
            if (pieceAtPosition != null) {
                if (pieceAtPosition.color == movingPiece.color) {
                    return Failure("Cannot jump over your own piece")
                } else {
                    enemyPieceCount++
                    lastEnemyPosition = checkPosition
                    if (enemyPieceCount > 1) {
                        return Failure("Cannot jump over multiple pieces")
                    }
                }
            }
        }
        
        if (enemyPieceCount == 0) {
            return Failure("No piece to jump over")
        }
        
        return Valid()
    }
}
