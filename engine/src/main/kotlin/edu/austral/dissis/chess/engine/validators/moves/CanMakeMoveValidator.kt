package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.validators.Validator

class CanMakeMoveValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val piece = game.board.getPieceAt(movement.from) ?: return Failure("No piece found")
        val pieceValidator = game.pieceMovementsValidators[piece]
            ?: return Failure("No movement rules for this piece")
        return pieceValidator.validate(movement, game)
    }
}