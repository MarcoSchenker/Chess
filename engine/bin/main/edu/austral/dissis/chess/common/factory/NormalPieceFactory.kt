package edu.austral.dissis.chess.common.factory

import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.types.PieceType
import edu.austral.dissis.chess.common.types.PlayerColor

class NormalPieceFactory : PieceFactory {
    override fun createPiece(name: PieceType, color: PlayerColor, id: String): Piece {
        return Piece(color, name, id)
    }
}