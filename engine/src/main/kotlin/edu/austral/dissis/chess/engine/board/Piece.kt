package edu.austral.dissis.chess.engine.board

import edu.austral.dissis.chess.engine.types.PieceType
import edu.austral.dissis.chess.engine.types.PlayerColor

data class Piece(
    val color: PlayerColor,
    val type : PieceType,
    val id: String
) {
}