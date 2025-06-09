package edu.austral.dissis.chess.common.factory

import edu.austral.dissis.chess.common.types.PieceType
import edu.austral.dissis.chess.engine.validators.operators.AndValidator

interface RulesFactory {
    fun createRules(name: PieceType) : AndValidator
}