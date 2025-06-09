package edu.austral.dissis.chess.common.moves

import edu.austral.dissis.chess.common.game.Game

interface Mover {
    fun canExecuteMove(game: Game, movement: Movement): Boolean
    fun move(game: Game, movement: Movement): Game
}