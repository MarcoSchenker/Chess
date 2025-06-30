package edu.austral.dissis.checkers.validators.moves

import edu.austral.dissis.checkers.types.CheckersPieceName
import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator
import kotlin.math.abs

class CheckersJumpValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece to move")

        // A los reyes no se les aplica esta regla de salto
        if (movingPiece.type == CheckersPieceName.KING) {
            return Valid()
        }

        // Validar que el movimiento es un salto
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        if (noJumping(colDiff, rowDiff)) {
            return Valid() // Not a jump move, let other validators handle it
        }

        // Encontrar la pieza saltada
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            Column(middleCol),
            Row(middleRow)
        )

        val jumpedPiece = game.board.getPieceAt(middlePosition)
            ?: return Failure("No piece to jump over")
        if (jumpedPiece.color == movingPiece.color) {
            return Failure("Cannot jump over your own piece")
        }

        return Valid()
    }

    private fun noJumping(colDiff: Int, rowDiff: Int) =
        abs(colDiff) != 2 || abs(rowDiff) != 2
}