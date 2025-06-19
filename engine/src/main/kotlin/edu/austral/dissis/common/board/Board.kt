package edu.austral.dissis.common.board

import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.types.PlayerColor

class Board(val rows: edu.austral.dissis.common.board.Row, val columns: edu.austral.dissis.common.board.Column, val pieces: Map<edu.austral.dissis.common.board.Position, edu.austral.dissis.common.board.Piece>) {
    fun getPieceAt(position: edu.austral.dissis.common.board.Position): edu.austral.dissis.common.board.Piece? {
        return pieces[position]
    }
    fun getPieces(): List<edu.austral.dissis.common.board.Position> {
        return pieces.keys.toList()
    }
    fun getWhitePieces(): Map<edu.austral.dissis.common.board.Position, edu.austral.dissis.common.board.Piece> {
        return pieces.filter { it.value.color == PlayerColor.WHITE }
    }
    fun getBlackPieces(): Map<edu.austral.dissis.common.board.Position, edu.austral.dissis.common.board.Piece> {
        return pieces.filter { it.value.color == PlayerColor.BLACK }
    }
    fun setPieceAt(movement: Movement, piece: edu.austral.dissis.common.board.Piece): edu.austral.dissis.common.board.Board {
        return edu.austral.dissis.common.board.Board(rows, columns, pieces - movement.from + (movement.to to piece))
    }
    fun removePiece(position: edu.austral.dissis.common.board.Position): edu.austral.dissis.common.board.Board {
        return edu.austral.dissis.common.board.Board(rows, columns, pieces - position)
    }
    fun addPiece(position: edu.austral.dissis.common.board.Position, piece: edu.austral.dissis.common.board.Piece): edu.austral.dissis.common.board.Board {
        return edu.austral.dissis.common.board.Board(rows, columns, pieces + (position to piece))
    }
    fun getAllOccupiedPositions(): List<edu.austral.dissis.common.board.Position> {
        return pieces.keys.toList()
    }

    fun getAllPossiblePositions() : List<edu.austral.dissis.common.board.Position> {
        val positions = mutableListOf<edu.austral.dissis.common.board.Position>()
        for (i in 1 until rows.value + 1) {
            for (j in 1 until columns.value + 1) {
                positions.add(
                    edu.austral.dissis.common.board.Position(
                        edu.austral.dissis.common.board.Column(i),
                        edu.austral.dissis.common.board.Row(j)
                    )
                )
            }
        }
        return positions
    }    fun move(movement: Movement): edu.austral.dissis.common.board.Board {
        val piece = getPieceAt(movement.from) ?: throw NoSuchElementException("No piece found")
        val newPositions = pieces - movement.from + (movement.to to piece)
        return edu.austral.dissis.common.board.Board(rows, columns, newPositions)
    }
}