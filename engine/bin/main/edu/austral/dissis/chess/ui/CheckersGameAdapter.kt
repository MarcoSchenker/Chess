package edu.austral.dissis.chess.ui

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.gui.ChessPiece
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class CheckersGameAdapter {
    
    fun convertPieces(game: Game): List<ChessPiece> {
        val board = game.board
        val chessPieces = mutableListOf<ChessPiece>()
        
        for (piece in board.pieces) {
            val position: edu.austral.dissis.chess.gui.Position =
                edu.austral.dissis.chess.gui.Position(piece.key.row.value, piece.key.col.value)
            
            // Map checkers pieces to chess pieces for visualization
            val pieceTypeId = when (piece.value.type) {
                CheckersPieceName.MAN -> "pawn"    // Men represented as pawns
                CheckersPieceName.KING -> "queen"  // Kings represented as queens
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
