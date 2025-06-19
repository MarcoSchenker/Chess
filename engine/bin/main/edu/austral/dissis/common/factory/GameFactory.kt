package edu.austral.dissis.common.factory

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.validators.operators.AndValidator

interface GameFactory {
    fun createGame() : Game
    fun assignRules(board: edu.austral.dissis.common.board.Board) : Map<Piece, AndValidator>
}