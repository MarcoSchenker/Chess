package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.validators.Validator

class NotEatingSameColorValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        TODO("Not yet implemented")
    }
}