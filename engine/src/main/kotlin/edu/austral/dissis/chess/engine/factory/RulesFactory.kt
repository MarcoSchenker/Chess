package edu.austral.dissis.chess.engine.factory

import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.validators.operators.AndValidator

interface RulesFactory {
    fun createRules(name: PieceName) : AndValidator
}