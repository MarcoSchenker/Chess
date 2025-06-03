package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator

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