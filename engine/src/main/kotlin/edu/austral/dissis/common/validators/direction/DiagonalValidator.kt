package edu.austral.dissis.common.validators.direction

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator
import kotlin.math.abs

class DiagonalValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (abs(movement.to.col.value - movement.from.col.value) == abs(movement.to.row.value - movement.from.row.value)) Valid()
        else Failure("You should move diagonally")
    }
}