package edu.austral.dissis.common.factory

import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.common.validators.operators.AndValidator

interface RulesFactory {
    fun createRules(name: PieceType) : AndValidator
}