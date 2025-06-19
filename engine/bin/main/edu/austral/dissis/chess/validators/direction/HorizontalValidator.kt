package edu.austral.dissis.chess.validators.direction

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class HorizontalValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (movement.from.col.value != movement.to.col.value && movement.from.row.value == movement.to.row.value) Valid()
        else {
            Failure("You should move horizontally")
        }
    }
}