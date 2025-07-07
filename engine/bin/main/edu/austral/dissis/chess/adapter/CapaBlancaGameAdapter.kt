package edu.austral.dissis.chess.adapter

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.chess.gui.ChessPiece
import edu.austral.dissis.chess.gui.Position
import edu.austral.dissis.chess.types.PieceName

class CapaBlancaGameAdapter {
    fun convertPieces(game: Game): List<ChessPiece> {
        val board = game.board
        val chessPieces = mutableListOf<ChessPiece>()

        for (piece in board.pieces) {
            val position = Position(piece.key.row.value, piece.key.col.value)

            // Map internal piece types to UI piece types
            val pieceTypeId = when (piece.value.type) {
                PieceName.PAWN -> "pawn"
                PieceName.ROOK -> "rook"
                PieceName.KNIGHT -> "knight"
                PieceName.BISHOP -> "bishop"
                PieceName.QUEEN -> "queen"
                PieceName.KING -> "king"
                PieceName.ARCHBISHOP -> "archbishop" // Custom piece
                PieceName.CHANCELLOR -> "chancellor" // Custom piece
                else -> piece.value.type.toString().lowercase()
            }

            val pieceColor = if (piece.value.color == PlayerColor.WHITE) {
                edu.austral.dissis.chess.gui.PlayerColor.WHITE
            } else {
                edu.austral.dissis.chess.gui.PlayerColor.BLACK
            }

            chessPieces.add(ChessPiece(piece.value.id, pieceColor, position, pieceTypeId))
        }
        return chessPieces
    }
}