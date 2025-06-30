package edu.austral.dissis.chess.validators.moves

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.validators.Validator

class MoveQuantityValidator (val moveAmountNecessary: Int):
    Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val actualPiece = movement.board.getPieceAt(movement.from) ?: throw NoSuchElementException("No piece found")
        return if (hasMovedTimes(game, actualPiece)) {
            Valid()
        } else Failure("Invalid amount of movements")
    }

    private fun hasMovedTimes(
        game: Game,
        actualPiece: Piece
    ) = game.moveHistory.getMoveCount(actualPiece.id) == moveAmountNecessary
}