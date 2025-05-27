package edu.austral.dissis.chess.engine.turns

import edu.austral.dissis.chess.engine.types.PlayerColor

class ClassicChessTurn(var currentTurn: PlayerColor = PlayerColor.WHITE) : Turn {
    override fun getCurrentTurn(): PlayerColor {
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
}