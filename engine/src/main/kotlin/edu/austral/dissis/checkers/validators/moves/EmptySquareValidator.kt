package edu.austral.dissis.checkers.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class EmptySquareValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val destinationPiece = game.board.getPieceAt(movement.to)
        return if (destinationPiece == null) {
            Valid()
        } else {
            Failure("Destination square must be empty")
        }
    }
}
