package edu.austral.dissis.chess.engine.game.result

import edu.austral.dissis.chess.engine.game.Game

class NextMoveResult (newGameResult : Game) : GameResult {
    val newGameResult: Game = newGameResult

    override fun toString(): String {
        return "NextMoveResult(newGameResult=$newGameResult)"
    }
}