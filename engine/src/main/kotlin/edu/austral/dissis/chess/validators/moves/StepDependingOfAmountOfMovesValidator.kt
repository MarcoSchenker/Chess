package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.chess.types.PieceName
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.validators.Validator
import kotlin.math.abs

class StepDependingOfAmountOfMovesValidator (val moveAmountNecessary: Int, val step: Int, val pieceType: PieceName):
    Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val actualPiece = movement.board.getPieceAt(movement.from) ?: throw NoSuchElementException("No piece found")
        return if (actualPiece.type == pieceType && hasMovedTimes(game, actualPiece) && (getDistanceVertical(movement)
                    || getMovementHorizontal(movement))) {
            Valid()
        } else Failure("Invalid step with amount of movements")
    }

    private fun hasMovedTimes(
        game: Game,
        actualPiece: Piece
    ) = game.moveHistory.getMoveCount(actualPiece.id) == moveAmountNecessary

    private fun getMovementHorizontal(movement: Movement) =
        movement.from.row.value == movement.to.row.value && abs(movement.from.col.value - movement.to.col.value) == step

    private fun getDistanceVertical(movement: Movement) =
        movement.from.col.value == movement.to.col.value && (abs(movement.from.row.value - movement.to.row.value) == step)
}