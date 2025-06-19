package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.validators.Validator
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.result.Result

class EmptySquareValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val destinationPiece = movement.board.getPieceAt(movement.to)
        return if (destinationPiece == null) {
            Valid()
        } else {
            Failure("Destination square must be empty")
        }
    }
}
