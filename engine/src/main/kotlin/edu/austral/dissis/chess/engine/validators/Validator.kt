package edu.austral.dissis.chess.engine.validators

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Result

interface Validator {
    fun validate(movement: Movement, game: Game): Result
}