package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class NotEatingSameColorValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val fromPiece = movement.board.getPieceAt(movement.from)
        val toPiece = movement.board.getPieceAt(movement.to)

        if (fromPiece == null) {
            return Failure("No piece at starting position")
        }

        if (toPiece != null && fromPiece.color == toPiece.color) {
            return Failure("Cannot capture your own piece")
        }

        return Valid()
    }
}