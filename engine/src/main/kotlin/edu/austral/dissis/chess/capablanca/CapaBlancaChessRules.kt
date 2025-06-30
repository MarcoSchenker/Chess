package edu.austral.dissis.chess.capablanca

import edu.austral.dissis.chess.classic.ClassicChessRules
import edu.austral.dissis.common.validators.direction.DiagonalValidator
import edu.austral.dissis.common.factory.RulesFactory
import edu.austral.dissis.chess.types.PieceName
import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.common.validators.direction.CantMoveBackValidator
import edu.austral.dissis.chess.validators.direction.*
import edu.austral.dissis.chess.validators.moves.*
import edu.austral.dissis.chess.validators.obstacle.DiagonalObstacleValidator
import edu.austral.dissis.chess.validators.obstacle.HorizontalObstacleValidator
import edu.austral.dissis.chess.validators.obstacle.VerticalObstacleValidator
import edu.austral.dissis.common.validators.operators.AndValidator
import edu.austral.dissis.common.validators.operators.OrValidator

class CapaBlancaChessRules : RulesFactory {
    val classicChessRules = ClassicChessRules()
    override fun createRules(name: PieceType): AndValidator {
        return when (name) {
            PieceName.PAWN -> classicChessRules.pawnRules()
            PieceName.QUEEN -> classicChessRules.queenRules()
            PieceName.KNIGHT -> classicChessRules.knightRules()
            PieceName.BISHOP -> classicChessRules.bishopRules()
            PieceName.ROOK -> classicChessRules.rookRules()
            PieceName.KING -> classicChessRules.kingRules()
            PieceName.ARCHBISHOP -> archbishopRules()
            PieceName.CHANCELLOR -> chancellorRules()
            else -> throw IllegalArgumentException("Unknown piece name: $name")
        }
    }

    // Archbishop = Knight + Bishop
    fun archbishopRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(classicChessRules.knightRules()
                        , classicChessRules.bishopRules())
                    )
                )
            )
    }

    // Chancellor = Knight + Rook
    fun chancellorRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        classicChessRules.knightRules(),
                        classicChessRules.rookRules()
                    )
                )
            )
        )
    }
}