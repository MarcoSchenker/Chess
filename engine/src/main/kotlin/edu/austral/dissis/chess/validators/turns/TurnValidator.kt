package edu.austral.dissis.chess.validators.turns

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class TurnValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val piece = movement.board.getPieceAt(movement.from) ?: return Failure("No piece found")
        return if (piece.color == game.getCurrentTurn()) Valid()
        else Failure("It's not your turn, it's ${game.getCurrentTurn()} turn")
    }
}