package edu.austral.dissis.common.turns

import edu.austral.dissis.common.types.PlayerColor

interface Turn {
    fun currentColorTurn(): PlayerColor

    fun next() : Turn

    fun undo() : Turn

    fun oppositeColor(): PlayerColor {
        return when (currentColorTurn()) {
            PlayerColor.WHITE -> PlayerColor.BLACK
            PlayerColor.BLACK -> PlayerColor.WHITE
        }
    }
}