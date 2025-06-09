package edu.austral.dissis.chess.common.validators

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Result

interface Validator {
    fun validate(movement: Movement, game: Game): Result
}