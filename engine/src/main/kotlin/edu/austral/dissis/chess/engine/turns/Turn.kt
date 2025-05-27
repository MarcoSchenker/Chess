package edu.austral.dissis.chess.engine.turns

import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.types.PlayerColor

interface Turn {
    fun getCurrentTurn(): PlayerColor

    fun next() : Turn
}