package edu.austral.dissis.common.factory

import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.common.types.PlayerColor

interface PieceFactory {
    fun createPiece(name: PieceType, color: PlayerColor, id: String): Piece
}