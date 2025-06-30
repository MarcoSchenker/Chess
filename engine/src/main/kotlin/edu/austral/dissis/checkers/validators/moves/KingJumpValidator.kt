package edu.austral.dissis.checkers.validators.moves

import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator
import kotlin.math.abs

class KingJumpValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece to move")

        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        // Must be diagonal
        if (abs(colDiff) != abs(rowDiff)) {
            return Failure("King must move diagonally")
        }

        val distance = abs(colDiff)
        if (distance < 2) {
            return Valid() // Not a jump move, let other validators handle it
        }

        // Check path for an enemy piece
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        // For captures, we need to find one enemy piece and land immediately behind it
        var foundEnemy = false
        var enemyPosition = -1

        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.common.board.Column(checkCol),
                edu.austral.dissis.common.board.Row(checkRow)
            )

            val pieceAtPosition = game.board.getPieceAt(checkPosition)
            if (pieceAtPosition != null) {
                if (pieceAtPosition.color == movingPiece.color) {
                    return Failure("Cannot jump over your own piece")
                } else {
                    if (foundEnemy) {
                        return Failure("Cannot jump over multiple pieces")
                    }
                    foundEnemy = true
                    enemyPosition = i
                }
            }
        }

        if (!foundEnemy) {
            return Failure("No piece to jump over")
        }

        // King must land immediately behind the captured piece
        if (distance != enemyPosition + 1) {
            return Failure("King must land immediately behind the captured piece")
        }

        return Valid()
    }
}