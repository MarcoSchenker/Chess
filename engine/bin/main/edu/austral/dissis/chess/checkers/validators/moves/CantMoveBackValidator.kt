package edu.austral.dissis.chess.checkers.validators.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.types.PlayerColor

class CantMoveBackValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece to move")
        
        // Only applies to MAN pieces (KING pieces can move in all directions)
        if (movingPiece.type != CheckersPieceName.MAN) {
            return Valid()
        }
        
        val rowDiff = movement.to.row.value - movement.from.row.value
        
        return when (movingPiece.color) {
            PlayerColor.WHITE -> {
                // White pieces can only move forward (toward smaller row numbers)
                if (rowDiff < 0) Valid() else Failure("White men can only move forward")
            }
            PlayerColor.BLACK -> {
                // Black pieces can only move forward (toward larger row numbers)
                if (rowDiff > 0) Valid() else Failure("Black men can only move forward")
            }
        }
    }
}
