package edu.austral.dissis.common.board

import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.types.PlayerColor

class Board(val rows: Row, val columns: Column, val pieces: Map<Position, Piece>) {
    fun getPieceAt(position: Position): Piece? {
        return pieces[position]
    }
    fun getPieces(): List<Position> {
        return pieces.keys.toList()
    }
    fun getWhitePieces(): Map<Position, Piece> {
        return pieces.filter { it.value.color == PlayerColor.WHITE }
    }
    fun getBlackPieces(): Map<Position, Piece> {
        return pieces.filter { it.value.color == PlayerColor.BLACK }
    }
    fun setPieceAt(movement: Movement, piece: Piece): Board {
        return Board(rows, columns, pieces - movement.from + (movement.to to piece))
    }
    fun removePiece(position: Position): Board {
        return Board(rows, columns, pieces - position)
    }
    fun addPiece(position: Position, piece: Piece): Board {
        return Board(rows, columns, pieces + (position to piece))
    }
    fun getAllOccupiedPositions(): List<Position> {
        return pieces.keys.toList()
    }

    fun getAllPossiblePositions() : List<Position> {
        val positions = mutableListOf<Position>()
        for (i in 1 until rows.value + 1) {
            for (j in 1 until columns.value + 1) {
                positions.add(
                    Position(
                        Column(i),
                        Row(j)
                    )
                )
            }
        }
        return positions
    }    fun move(movement: Movement): Board {
        val piece = getPieceAt(movement.from) ?: throw NoSuchElementException("No piece found")
        val newPositions = pieces - movement.from + (movement.to to piece)
        return Board(rows, columns, newPositions)
    }
}