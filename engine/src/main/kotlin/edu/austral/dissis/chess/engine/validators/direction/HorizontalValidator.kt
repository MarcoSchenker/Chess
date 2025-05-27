package edu.austral.dissis.chess.engine.validators.direction

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

class HorizontalValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (movement.from.col.value != movement.to.col.value && movement.from.row.value == movement.to.row.value) Valid()
        else {
            Failure("You should move horizontally")
        }
    }
}