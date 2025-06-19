package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.validators.Validator

class CanMakeMoveValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val piece = game.board.getPieceAt(movement.from) ?: return Failure("No piece found")
        val pieceValidator = game.pieceMovementsValidators[piece]
            ?: return Failure("No movement rules for this piece")
        return pieceValidator.validate(movement, game)
    }
}