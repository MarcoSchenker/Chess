package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

class EatingValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val destination = movement.board.getPieceAt(movement.to)
        return if (destination != null) Valid() else Failure("You can only move diagonally when capturing a piece")
    }
}