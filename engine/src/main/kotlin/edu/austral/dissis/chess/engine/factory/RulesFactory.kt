package edu.austral.dissis.chess.engine.factory

import edu.austral.dissis.chess.engine.types.PieceType
import edu.austral.dissis.chess.engine.validators.operators.AndValidator

interface RulesFactory {
    fun createRules(name: PieceType) : AndValidator
}