package edu.austral.dissis.chess.common.validators.ending

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.result.GameResult
import edu.austral.dissis.chess.common.moves.Movement

interface EndGameValidator {
    fun validate(movement: Movement, game: Game) : GameResult
}