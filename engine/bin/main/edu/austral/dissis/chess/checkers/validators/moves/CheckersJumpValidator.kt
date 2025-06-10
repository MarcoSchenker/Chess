package edu.austral.dissis.chess.checkers.validators.moves

import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator

class CheckersJumpValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece to move")

        // If it's a King, don't apply forced-jump validation
        // Kings can move diagonally any number of spaces without capturing
        if (movingPiece.type == CheckersPieceName.KING) {
            return Valid()
        }

        // Only validate for 2-step diagonal moves (jumps)
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        if (kotlin.math.abs(colDiff) != 2 || kotlin.math.abs(rowDiff) != 2) {
            return Valid() // Not a jump move, let other validators handle it
        }

        // Find the middle position (the piece being jumped over)
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            edu.austral.dissis.chess.common.board.Column(middleCol),
            edu.austral.dissis.chess.common.board.Row(middleRow)
        )

        val jumpedPiece = game.board.getPieceAt(middlePosition)
            ?: return Failure("No piece to jump over")

        // Verify the jumped piece is of opposite color
        if (jumpedPiece.color == movingPiece.color) {
            return Failure("Cannot jump over your own piece")
        }

        return Valid()
    }
}