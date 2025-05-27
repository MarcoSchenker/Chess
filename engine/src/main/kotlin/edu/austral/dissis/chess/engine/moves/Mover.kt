package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game

interface Mover {
    fun canExecuteMove(game: Game, movement: Movement): Boolean
    fun move(game: Game, movement: Movement): Game
}