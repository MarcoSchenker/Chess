package edu.austral.dissis.chess.checkers.classic

import edu.austral.dissis.chess.common.factory.RulesFactory
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.types.PieceType
import edu.austral.dissis.chess.engine.validators.direction.*
import edu.austral.dissis.chess.engine.validators.moves.*
import edu.austral.dissis.chess.engine.validators.obstacle.DiagonalObstacleValidator
import edu.austral.dissis.chess.engine.validators.operators.AndValidator
import edu.austral.dissis.chess.engine.validators.operators.OrValidator
import edu.austral.dissis.chess.checkers.validators.moves.CheckersJumpValidator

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
                        // Normal diagonal move to empty square
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                StepValidator(1),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                CantMoveBackValidator()
                            )
                        ),                        // Diagonal capture (jump over enemy piece)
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
                        // Normal diagonal move to empty square (any direction, any distance)
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),
                                InsideBoardValidator(),
                                EmptySquareValidator()
                            )
                        ),                        // Diagonal capture (jump over enemy piece, any distance)
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                CheckersJumpValidator()
                            )
                        )
                    )
                )
            )
        )
    }
}
