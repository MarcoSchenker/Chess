package edu.austral.dissis.chess.engine.validators.operators

import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.Validator

class OrValidator(val validators: List<Validator>) : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        // Chequeo si al menos uno de los validadores devuelve un resultado válido
        return if (validators.any { it.validate(movement, game) is Valid }) Valid()
        else {
            Failure("Movement does not satisfy any of the validators")
        }
    }
}