package edu.austral.dissis.chess.checkers.classic

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.common.factory.BoardFactory
import edu.austral.dissis.chess.common.factory.NormalPieceFactory
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.types.PlayerColor

class CheckersBoardFactory : BoardFactory {
    val piecesFactory : NormalPieceFactory = NormalPieceFactory()
    override fun createBoard(rows: Int, cols: Int): Board {
        val pieces = mutableMapOf<Position, edu.austral.dissis.chess.common.board.Piece>()
        
        // Black pieces on rows 1-3 (only on dark squares)
        for (row in 1..3) {
            for (col in 1..8) {
                // Place pieces only on dark squares (where row + col is odd)
                if ((row + col) % 2 == 1) {
                    pieces[Position(Column(col), Row(row))] = 
                        piecesFactory.createPiece(CheckersPieceName.MAN, PlayerColor.BLACK, "black_man_${col}_${row}")
                }
            }
        }
        
        // White pieces on rows 6-8 (only on dark squares)
        for (row in 6..8) {
            for (col in 1..8) {
                // Place pieces only on dark squares (where row + col is odd)
                if ((row + col) % 2 == 1) {
                    pieces[Position(Column(col), Row(row))] = 
                        piecesFactory.createPiece(CheckersPieceName.MAN, PlayerColor.WHITE, "white_man_${col}_${row}")
                }
            }
        }
        
        return Board(Row(rows), Column(cols), pieces)
    }
}
