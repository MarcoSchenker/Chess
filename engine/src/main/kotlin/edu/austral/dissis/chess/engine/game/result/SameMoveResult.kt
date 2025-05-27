package edu.austral.dissis.chess.engine.game.result

class SameMoveResult(error: String) : GameResult {
    val error: String = error

    override fun toString(): String {
        return "SameMoveResult(error='$error')"
    }
}