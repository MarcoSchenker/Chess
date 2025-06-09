package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.validators.Validator
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.result.Result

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
