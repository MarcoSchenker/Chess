package edu.austral.dissis.checkers.classic

import edu.austral.dissis.common.factory.RulesFactory
import edu.austral.dissis.checkers.types.CheckersPieceName
import edu.austral.dissis.common.validators.direction.DiagonalValidator
import edu.austral.dissis.common.types.PieceType
import edu.austral.dissis.chess.validators.moves.*
import edu.austral.dissis.chess.validators.obstacle.DiagonalObstacleValidator
import edu.austral.dissis.common.validators.operators.AndValidator
import edu.austral.dissis.common.validators.operators.OrValidator
import edu.austral.dissis.checkers.validators.moves.CheckersJumpValidator
import edu.austral.dissis.checkers.validators.moves.CantMoveBackValidator
import edu.austral.dissis.checkers.validators.moves.EmptySquareValidator
import edu.austral.dissis.checkers.validators.moves.KingJumpValidator

class CheckersRules : RulesFactory {
    override fun createRules(name: PieceType): AndValidator {
        return when (name) {
            CheckersPieceName.MAN -> manRules()
            CheckersPieceName.KING -> kingRules()
            else -> throw IllegalArgumentException("Unknown piece name: $name")
        }
    }
    fun manRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                StepValidator(1),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                CantMoveBackValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                StepValidator(2),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                CantMoveBackValidator(),
                                CheckersJumpValidator()
                            )
                        )
                    )
                )
            )
        )
    }
    fun kingRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        // Normal diagonal movement sin captura
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),
                                InsideBoardValidator(),
                                EmptySquareValidator()
                            )
                        ),
                        // Jump moves (capturas)
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                KingJumpValidator()
                            )
                        )
                    )
                )
            )
        )
    }
}
