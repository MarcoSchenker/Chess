package edu.austral.dissis.chess.engine.validators.direction

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator
import kotlin.math.abs

class DiagonalValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (abs(movement.to.col.value - movement.from.col.value) == abs(movement.to.row.value - movement.from.row.value)) Valid()
        else Failure("You should move diagonally")
    }
}