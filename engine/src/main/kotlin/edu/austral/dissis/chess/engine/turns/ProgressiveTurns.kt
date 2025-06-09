package edu.austral.dissis.chess.engine.turns

import edu.austral.dissis.chess.common.turns.Turn
import edu.austral.dissis.chess.common.types.PlayerColor

class ProgressiveTurns(var currentTurn : PlayerColor = PlayerColor.WHITE, var amountOfMovesInTurn : Int = 1, var counter : Int = 1) :
    Turn {
    override fun currentColorTurn(): PlayerColor {
        return currentTurn
    }

    override fun next(): Turn {
        if (
            currentTurn == PlayerColor.WHITE && amountOfMovesInTurn == counter
        ) {
            currentTurn = PlayerColor.BLACK
            amountOfMovesInTurn += 1
        } else if (currentTurn == PlayerColor.BLACK && amountOfMovesInTurn == counter) {
            currentTurn = PlayerColor.WHITE
            amountOfMovesInTurn += 1
        } else {
            counter += 1
        }
        return ProgressiveTurns(currentTurn)
    }

    override fun undo(): Turn {
        if (
            currentTurn == PlayerColor.WHITE && amountOfMovesInTurn == counter
        ) {
            currentTurn = PlayerColor.BLACK
            amountOfMovesInTurn -= 1
        } else if (currentTurn == PlayerColor.BLACK && amountOfMovesInTurn == counter) {
            currentTurn = PlayerColor.WHITE
            amountOfMovesInTurn -= 1
        } else {
            counter -= 1
        }
        return ProgressiveTurns(currentTurn, amountOfMovesInTurn, counter)
    }
}