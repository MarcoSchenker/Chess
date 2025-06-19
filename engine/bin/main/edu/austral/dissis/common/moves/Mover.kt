package edu.austral.dissis.common.moves

import edu.austral.dissis.common.game.Game

interface Mover {
    fun canExecuteMove(game: Game, movement: Movement): Boolean
    fun move(game: Game, movement: Movement): Game
}