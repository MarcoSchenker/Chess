package edu.austral.dissis.common.game.result

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.types.PlayerColor

class FinishedGame(val winner: PlayerColor, newGameResult : Game) : GameResult {
    val newGameResult: Game = newGameResult
    override fun toString(): String {
        return "FinishedGame(winner=$winner)"
    }
}