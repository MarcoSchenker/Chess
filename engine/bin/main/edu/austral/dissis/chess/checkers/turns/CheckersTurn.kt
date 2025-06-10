package edu.austral.dissis.chess.checkers.turns

import edu.austral.dissis.chess.common.turns.Turn
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.common.board.Piece

class CheckersTurn(
    private val currentColor: PlayerColor = PlayerColor.WHITE,
    val restrictedPiece: Piece? = null  // Changed from private val to val
) : Turn {

    override fun currentColorTurn(): PlayerColor = currentColor

    override fun next(): Turn = CheckersTurn(
        if (currentColor == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE,
        null
    )

    override fun undo(): Turn {
        return next()
    }

    fun restrictToPiece(piece: Piece): CheckersTurn = CheckersTurn(currentColor, piece)
}