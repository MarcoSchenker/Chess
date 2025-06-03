package edu.austral.dissis.chess.engine.validators.direction

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator

class CantMoveBackValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val color = game.board.getPieceAt(movement.from)?.color ?: return Failure("No piece found in the from position")
        return if (color == PlayerColor.WHITE && movesUp(movement)) Valid()
        else if (color == PlayerColor.BLACK && movesDown(movement)) Valid()
        else Failure("You can't move back, this piece can only move forward")
    }


    private fun movesUp(movement: Movement) = movement.from.row.value > movement.to.row.value

    private fun movesDown(movement: Movement) = movement.from.row.value < movement.to.row.value
}