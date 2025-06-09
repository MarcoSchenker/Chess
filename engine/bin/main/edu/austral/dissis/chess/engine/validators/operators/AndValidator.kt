package edu.austral.dissis.chess.engine.validators.operators

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.validators.Validator

class AndValidator(val validators: List<Validator>) : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        // Chequeo si todos los validat9ors devuelven un resultado válido
        return if (validators.all { it.validate(movement, game) is Valid }) Valid()
        else {
            Failure("Movement does not satisfy all validators")
        }
    }
}