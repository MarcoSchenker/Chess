package edu.austral.dissis.common.factory

import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.common.types.PlayerColor

class NormalPieceFactory : PieceFactory {
    override fun createPiece(name: PieceType, color: PlayerColor, id: String): Piece {
        return Piece(color, name, id)
    }
}