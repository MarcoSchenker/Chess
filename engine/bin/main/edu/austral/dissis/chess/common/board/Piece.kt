package edu.austral.dissis.chess.common.board

import edu.austral.dissis.chess.common.types.PieceType
import edu.austral.dissis.chess.common.types.PlayerColor

data class Piece(
    val color: PlayerColor,
    val type : PieceType,
    val id: String
) {
}