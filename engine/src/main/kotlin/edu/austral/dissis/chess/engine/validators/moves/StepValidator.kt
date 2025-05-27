package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator
import kotlin.math.abs

class StepValidator(private val step: Int) : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val deltaCol = movement.to.col.value - movement.from.col.value
        val deltaRow = movement.to.row.value - movement.from.row.value

        return if ((abs(deltaCol) == step && abs(deltaRow) == 0) ||
            (abs(deltaCol) == 0 && abs(deltaRow) == step) ||
            (abs(deltaCol) == step && abs(deltaRow) == step)) Valid()
        else Failure("It can't move this number of squares")
    }
}