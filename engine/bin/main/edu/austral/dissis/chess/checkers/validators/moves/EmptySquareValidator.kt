package edu.austral.dissis.chess.checkers.validators.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator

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
