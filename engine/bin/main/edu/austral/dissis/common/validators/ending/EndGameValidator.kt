package edu.austral.dissis.common.validators.ending

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.GameResult
import edu.austral.dissis.common.moves.Movement

interface EndGameValidator {
    fun validate(movement: Movement, game: Game) : GameResult
}