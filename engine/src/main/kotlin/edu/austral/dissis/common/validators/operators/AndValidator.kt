package edu.austral.dissis.common.validators.operators

import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.result.Result
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.validators.Validator

class AndValidator(val validators: List<Validator>) : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        // Chequeo si todos los validat9ors devuelven un resultado válido
        return if (validators.all { it.validate(movement, game) is Valid }) Valid()
        else {
            Failure("Movement does not satisfy all validators")
        }
    }
}