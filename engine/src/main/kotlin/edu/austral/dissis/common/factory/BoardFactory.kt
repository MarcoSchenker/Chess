package edu.austral.dissis.common.factory

import edu.austral.dissis.common.board.Board

interface BoardFactory {
    fun createBoard(rows: Int, cols: Int): edu.austral.dissis.common.board.Board
}