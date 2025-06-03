package edu.austral.dissis.chess.engine.validators.obstacle

import edu.austral.dissis.chess.engine.board.Column
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.board.Row
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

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