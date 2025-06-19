package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class EatingValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val destination = movement.board.getPieceAt(movement.to)
        return if (destination != null) Valid() else Failure("You can only move diagonally when capturing a piece")
    }
}