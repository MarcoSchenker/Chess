package edu.austral.dissis.chess.engine.factory

import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.types.PieceType
import edu.austral.dissis.chess.engine.types.PlayerColor

interface PieceFactory {
    fun createPiece(name: PieceType, color: PlayerColor, id: String): Piece
}