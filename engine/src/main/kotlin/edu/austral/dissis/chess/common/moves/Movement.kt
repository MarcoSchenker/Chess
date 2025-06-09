package edu.austral.dissis.chess.common.moves

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Position

data class Movement(
    val from: Position,
    val to: Position,
    val board: Board,
) {
}