package edu.austral.dissis.common.moves

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.board.Position

data class Movement(
    val from: Position,
    val to: Position,
    val board: edu.austral.dissis.common.board.Board,
) {
}