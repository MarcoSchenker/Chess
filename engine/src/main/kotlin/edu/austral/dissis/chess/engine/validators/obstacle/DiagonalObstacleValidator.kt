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
import edu.austral.dissis.chess.engine.validators.direction.DiagonalValidator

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
            currentCol += Column(colStep)
        }
        return Valid()
    }
}