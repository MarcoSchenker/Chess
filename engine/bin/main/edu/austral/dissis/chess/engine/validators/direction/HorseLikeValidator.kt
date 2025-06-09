package edu.austral.dissis.chess.engine.validators.direction

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator
import kotlin.math.abs

class HorseLikeValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val deltaRow = abs(movement.from.row.value - movement.to.row.value)
        val deltaCol = abs(movement.from.col.value - movement.to.col.value)
        return if ((deltaRow == 1 && deltaCol == 2) || (deltaRow == 2 && deltaCol == 1)) Valid()
        else Failure("You should move like a horse (L-shaped move)")
    }
}