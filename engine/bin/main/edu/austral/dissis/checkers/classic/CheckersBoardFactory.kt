package edu.austral.dissis.checkers.classic

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.common.factory.BoardFactory
import edu.austral.dissis.common.factory.NormalPieceFactory
import edu.austral.dissis.checkers.types.CheckersPieceName
import edu.austral.dissis.common.types.PlayerColor

class CheckersBoardFactory : BoardFactory {
    val piecesFactory : NormalPieceFactory = NormalPieceFactory()
    override fun createBoard(rows: Int, cols: Int): edu.austral.dissis.common.board.Board {
        val pieces = mutableMapOf<Position, edu.austral.dissis.common.board.Piece>()
        
        // Solo en las diagonales
        for (row in 1..3) {
            for (col in 1..8) {
                if ((row + col) % 2 == 1) {
                    pieces[Position(Column(col), Row(row))] = 
                        piecesFactory.createPiece(CheckersPieceName.MAN, PlayerColor.BLACK, "black_man_${col}_${row}")
                }
            }
        }

        for (row in 6..8) {
            for (col in 1..8) {
                if ((row + col) % 2 == 1) {
                    pieces[Position(Column(col), Row(row))] = 
                        piecesFactory.createPiece(CheckersPieceName.MAN, PlayerColor.WHITE, "white_man_${col}_${row}")
                }
            }
        }
        
        return edu.austral.dissis.common.board.Board(Row(rows), Column(cols), pieces)
    }
}
