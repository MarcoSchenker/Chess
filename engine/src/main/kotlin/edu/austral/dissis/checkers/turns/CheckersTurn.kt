package edu.austral.dissis.checkers.turns

import edu.austral.dissis.common.turns.Turn
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.common.board.Piece

class CheckersTurn(
    private val currentColor: PlayerColor = PlayerColor.WHITE,
    val restrictedPiece: Piece? = null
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