package edu.austral.dissis.chess.engine.board

import edu.austral.dissis.chess.engine.types.PieceType
import edu.austral.dissis.chess.engine.types.PlayerColor

data class Piece(
    val color: PlayerColor,
    val type : PieceType,
    val amountOfMoves: Int = 0,
    ) {
    fun move(): Piece{
        return Piece(color, type, amountOfMoves+1)
    }
    fun hasMoved(): Boolean{
        return amountOfMoves > 0
    }
}