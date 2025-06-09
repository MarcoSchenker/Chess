package edu.austral.dissis.chess.common.factory

import edu.austral.dissis.chess.common.board.Board

interface BoardFactory {
    fun createBoard(rows: Int, cols: Int): Board
}