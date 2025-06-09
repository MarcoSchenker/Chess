package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.validators.Validator

class EvadingNullValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        TODO("Not yet implemented")
    }
}