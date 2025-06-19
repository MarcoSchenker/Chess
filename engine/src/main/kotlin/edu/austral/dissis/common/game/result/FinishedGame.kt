package edu.austral.dissis.common.game.result

import edu.austral.dissis.common.types.PlayerColor

class FinishedGame(val winner: PlayerColor) : GameResult {
    override fun toString(): String {
        return "FinishedGame(winner=$winner)"
    }
}