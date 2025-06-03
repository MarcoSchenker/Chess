package edu.austral.dissis.chess.engine.factory

import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.types.PieceType
import edu.austral.dissis.chess.engine.types.PlayerColor

class NormalPieceFactory : PieceFactory{
    override fun createPiece(name: PieceType, color: PlayerColor): Piece {
        return Piece(color, name, 0)
    }
}