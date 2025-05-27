package edu.austral.dissis.chess.engine.validators.ending

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.game.result.GameResult
import edu.austral.dissis.chess.engine.moves.Movement

interface EndGameValidator {
    fun validate(movement: Movement, game: Game) : GameResult
}