package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

class InsideBoardValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val board = movement.board
        val maxRow = board.rows.value
        val maxCol = board.columns.value

        if (movement.from.row.value < 1 || movement.from.row.value > maxRow ||
            movement.from.col.value < 1 || movement.from.col.value > maxCol) {
            return Failure("Starting position is outside the board")
        }

        if (movement.to.row.value < 1 || movement.to.row.value > maxRow ||
            movement.to.col.value < 1 || movement.to.col.value > maxCol) {
            return Failure("Target position is outside the board")
        }

        return Valid()
    }
}