package edu.austral.dissis.common.board

import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.common.types.PlayerColor

data class Piece(
    val color: PlayerColor,
    val type : PieceType,
    val id: String
) {
}