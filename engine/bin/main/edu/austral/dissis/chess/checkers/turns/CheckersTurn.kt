package edu.austral.dissis.chess.checkers.turns

import edu.austral.dissis.chess.common.turns.Turn
import edu.austral.dissis.chess.common.types.PlayerColor

class CheckersTurn(var currentTurn: PlayerColor = PlayerColor.WHITE) : Turn {
    override fun currentColorTurn(): PlayerColor {
        return currentTurn
    }

    override fun next(): Turn {
        currentTurn = if (currentTurn == PlayerColor.WHITE) {
            PlayerColor.BLACK
        } else {
            PlayerColor.WHITE
        }
        return CheckersTurn(currentTurn)
    }

    override fun undo(): Turn {
        return next()
    }
}
