package edu.austral.dissis.chess.validators.obstacle

import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator
import edu.austral.dissis.common.validators.direction.DiagonalValidator

class DiagonalObstacleValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        if (DiagonalValidator().validate(movement, game) is Failure) return Failure("You should move diagonally")
        val board = game.board
        val from = movement.from
        val to = movement.to

        val rowStep = if (to.row.value > from.row.value) 1 else -1
        val colStep = if (to.col.value > from.col.value) 1 else -1

        var currentRow = from.row + Row(rowStep)
        var currentCol = from.col + Column(colStep)

        while (currentRow != to.row && currentCol != to.col) {
            val position = Position(currentCol, currentRow)
            if (board.getPieceAt(position) != null) {
                return Failure("Obstacle found at (${currentRow.value}, ${currentCol.value})")
            }
            currentRow += Row(rowStep)
            currentCol += edu.austral.dissis.common.board.Column(colStep)
        }
        return Valid()
    }
}