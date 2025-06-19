package edu.austral.dissis.chess.validators.obstacle

import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class VerticalObstacleValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val from = movement.from
        val to = movement.to
        val board = movement.board

        // Check if movement is vertical
        if (from.col.value != to.col.value) {
            return Valid() // Not a vertical move, so no obstacle check needed
        }

        // Determine direction (up or down)
        val direction = if (to.row.value > from.row.value) 1 else -1

        // Check each square between from and to
        var currentRow = from.row.value + direction
        while (currentRow != to.row.value) {
            val position = Position(from.col, Row(currentRow))
            if (board.getPieceAt(position) != null) {
                return Failure("Piece blocking vertical path")
            }
            currentRow += direction
        }

        return Valid()
    }
}