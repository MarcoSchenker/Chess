package edu.austral.dissis.chess.common.factory

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.validators.operators.AndValidator

interface GameFactory {
    fun createGame() : Game
    fun assignRules(board: Board) : Map<Piece, AndValidator>
}