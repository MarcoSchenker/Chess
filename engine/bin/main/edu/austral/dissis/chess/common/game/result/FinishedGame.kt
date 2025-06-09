package edu.austral.dissis.chess.common.game.result

import edu.austral.dissis.chess.common.types.PlayerColor

class FinishedGame(val winner: PlayerColor) : GameResult {
    override fun toString(): String {
        return "FinishedGame(winner=$winner)"
    }
}