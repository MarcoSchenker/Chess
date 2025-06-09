package edu.austral.dissis.chess.engine.turns

import edu.austral.dissis.chess.common.turns.Turn
import edu.austral.dissis.chess.common.types.PlayerColor

class ClassicChessTurn(var currentTurn: PlayerColor = PlayerColor.WHITE) : Turn {
    override fun currentColorTurn(): PlayerColor {
        return (currentTurn)
    }

    override fun next(): Turn {
        currentTurn = if (currentTurn == PlayerColor.WHITE) {
            PlayerColor.BLACK
        } else {
            PlayerColor.WHITE
        }
        return (ClassicChessTurn(currentTurn))
    }

    override fun undo(): Turn {
        return next() // In classic chess, undoing a turn is the same as going to the next turn
    }
}