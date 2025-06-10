package edu.austral.dissis.chess.engine.validators.obstacle

import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator
import edu.austral.dissis.chess.common.validators.direction.DiagonalValidator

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
            currentCol += edu.austral.dissis.chess.common.board.Column(colStep)
        }
        return Valid()
    }
}