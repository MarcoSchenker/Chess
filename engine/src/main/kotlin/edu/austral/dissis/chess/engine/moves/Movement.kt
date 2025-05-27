package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Position

data class Movement(
    val from: Position,
    val to: Position,
    val board: Board,
) {
}