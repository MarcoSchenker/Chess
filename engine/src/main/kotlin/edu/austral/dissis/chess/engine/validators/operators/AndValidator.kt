package edu.austral.dissis.chess.engine.validators.operators

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

class AndValidator(val validators: List<Validator>) : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        // Chequeo si todos los validat9ors devuelven un resultado válido
        return if (validators.all { it.validate(movement, game) is Valid }) Valid()
        else {
            Failure("Movement does not satisfy all validators")
        }
    }
}