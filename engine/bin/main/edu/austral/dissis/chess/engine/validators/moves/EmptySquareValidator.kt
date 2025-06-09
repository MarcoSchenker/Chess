package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.validators.Validator
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.result.Result

class EmptySquareValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result  {
        val destinationPiece = movement.board.getPieceAt(movement.to)
        return if (destinationPiece == null) {
            Valid()
        } else {
            Failure("Destination square must be empty")
        }
    }
}
