package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.chess.types.PieceName
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.common.validators.Validator

class PawnPromotionValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val board = movement.board
        val piece = board.getPieceAt(movement.from) ?: return Failure("No piece at position")

        // Only apply to pawns
        if (piece.type != PieceName.PAWN) {
            return Failure("Not a pawn movement")
        }

        // Check if the pawn is moving to the promotion rank (first row for white, last row for black)
        val promotionRank = if (piece.color == PlayerColor.WHITE) 1 else board.rows.value

        return if (movement.to.row.value == promotionRank) {
            Valid()
        } else {
            Failure("Not a promotion move")
        }
    }
}