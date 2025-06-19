package edu.austral.dissis.common.game.result

import edu.austral.dissis.common.game.Game

class NextMoveResult (newGameResult : Game) : GameResult {
    val newGameResult: Game = newGameResult

    override fun toString(): String {
        return "NextMoveResult(newGameResult=$newGameResult)"
    }
}