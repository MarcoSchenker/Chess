package edu.austral.dissis.chess.common.game.result

import edu.austral.dissis.chess.common.game.Game

class NextMoveResult (newGameResult : Game) : GameResult {
    val newGameResult: Game = newGameResult

    override fun toString(): String {
        return "NextMoveResult(newGameResult=$newGameResult)"
    }
}