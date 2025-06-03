package edu.austral.dissis.chess.ui

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.gui.ChessPiece

class ChessGameAdapter() {
    fun convertPieces(game: Game) : List<ChessPiece>{
        val board = game.board
        val chessPieces = mutableListOf<ChessPiece>()
        var i : Int = 0
        for (piece in board.pieces) {
            val position: edu.austral.dissis.chess.gui.Position =
                edu.austral.dissis.chess.gui.Position(piece.key.col.value, piece.key.row.value)
            val pieceType = piece.value.type
            val pieceTypeId = pieceType.toString().lowercase()
            if (piece.value.color == PlayerColor.WHITE) {
                var pieceColor: edu.austral.dissis.chess.gui.PlayerColor =
                    edu.austral.dissis.chess.gui.PlayerColor.WHITE
                chessPieces.add(ChessPiece(i.toString(), pieceColor, position, pieceTypeId))
            } else {
                var pieceColor: edu.austral.dissis.chess.gui.PlayerColor =
                    edu.austral.dissis.chess.gui.PlayerColor.BLACK
                chessPieces.add(ChessPiece(i.toString(), pieceColor, position, pieceTypeId))
            }
            i++
        }
        return chessPieces
    }
}