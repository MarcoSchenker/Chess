package edu.austral.dissis.chess.validators.obstacle

import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator
import edu.austral.dissis.chess.validators.direction.HorizontalValidator

class HorizontalObstacleValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        if (HorizontalValidator().validate(movement, game) is Failure) {
            return Failure("You should move horizontally")
        }
        val board = game.board
        val from = movement.from
        val to = movement.to
        val colStep = if (to.col.value > from.col.value) 1 else -1
        var currentCol = from.col + Column(colStep)
        while (currentCol != to.col) {
            val position: Position = Position(from.col + currentCol, from.row)
            if (board.getPieceAt(position) != null) {
                return Failure("Obstacle found at (${position.row.value}, ${position.col.value})")
            }
            currentCol += edu.austral.dissis.common.board.Column(colStep)
        }
        return Valid()
    }
}