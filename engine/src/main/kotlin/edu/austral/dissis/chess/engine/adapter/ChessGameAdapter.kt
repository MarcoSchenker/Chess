package edu.austral.dissis.chess.engine.adapter

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.gui.ChessPiece

class ChessGameAdapter() {    fun convertPieces(game: Game) : List<ChessPiece>{
        val board = game.board
        val chessPieces = mutableListOf<ChessPiece>()
        for (piece in board.pieces) {
            val position: edu.austral.dissis.chess.gui.Position =
                edu.austral.dissis.chess.gui.Position(piece.key.row.value, piece.key.col.value)
            val pieceType = piece.value.type
            val pieceTypeId = pieceType.toString().lowercase()
            val pieceColor = if (piece.value.color == PlayerColor.WHITE) {
                edu.austral.dissis.chess.gui.PlayerColor.WHITE
            } else {
                edu.austral.dissis.chess.gui.PlayerColor.BLACK
            }
            
            // Use the piece's unique ID from the engine instead of generating one based on position
            val uniqueId = piece.value.id
            chessPieces.add(ChessPiece(uniqueId, pieceColor, position, pieceTypeId))
        }
        return chessPieces
    }
}