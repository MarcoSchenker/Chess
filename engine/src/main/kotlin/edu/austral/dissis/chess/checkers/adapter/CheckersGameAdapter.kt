package edu.austral.dissis.chess.checkers.adapter

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.gui.ChessPiece
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.gui.Position

class CheckersGameAdapter {
    
    fun convertPieces(game: Game): List<ChessPiece> {
        val board = game.board
        val chessPieces = mutableListOf<ChessPiece>()
        
        for (piece in board.pieces) {
            val position: Position = Position(piece.key.row.value, piece.key.col.value)
            
            // Para vizualizacion
            val pieceTypeId = when (piece.value.type) {
                CheckersPieceName.MAN -> "pawn"    // Uso peones como piezas comunes
                CheckersPieceName.KING -> "queen"  // Uso reinas para piezas rey
                else -> piece.value.type.toString().lowercase()
            }
            
            val pieceColor = if (piece.value.color == PlayerColor.WHITE) {
                edu.austral.dissis.chess.gui.PlayerColor.WHITE
            } else {
                edu.austral.dissis.chess.gui.PlayerColor.BLACK
            }
            
            // Use the piece's unique ID from the engine
            val uniqueId = piece.value.id
            chessPieces.add(ChessPiece(uniqueId, pieceColor, position, pieceTypeId))
        }
        return chessPieces
    }
}
