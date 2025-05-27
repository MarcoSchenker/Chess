package edu.austral.dissis.chess.engine.game.result

import edu.austral.dissis.chess.engine.types.PlayerColor

class FinishedGame(val winner: PlayerColor) : GameResult {
    override fun toString(): String {
        return "FinishedGame(winner=$winner)"
    }
}