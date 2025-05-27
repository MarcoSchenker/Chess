package edu.austral.dissis.chess.engine.factory

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.validators.operators.AndValidator

interface GameFactory {
    fun createGame() : Game
    fun assignRules(board: Board) : Map<Piece, AndValidator>
}