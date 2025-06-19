package edu.austral.dissis.common.validators

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Result

interface Validator {
    fun validate(movement: Movement, game: Game): Result
}