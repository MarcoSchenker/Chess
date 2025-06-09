package edu.austral.dissis.chess.engine.validators.turns

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator

class TurnValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val piece = movement.board.getPieceAt(movement.from) ?: return Failure("No piece found")
        return if (piece.color == game.getCurrentTurn()) Valid()
        else Failure("It's not your turn, it's ${game.getCurrentTurn()} turn")
    }
}