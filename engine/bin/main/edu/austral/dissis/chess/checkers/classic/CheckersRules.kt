package edu.austral.dissis.chess.checkers.classic

import edu.austral.dissis.chess.common.factory.RulesFactory
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.validators.direction.DiagonalValidator
import edu.austral.dissis.chess.common.types.PieceType
import edu.austral.dissis.chess.engine.validators.moves.*
import edu.austral.dissis.chess.engine.validators.obstacle.DiagonalObstacleValidator
import edu.austral.dissis.chess.common.validators.operators.AndValidator
import edu.austral.dissis.chess.common.validators.operators.OrValidator
import edu.austral.dissis.chess.checkers.validators.moves.CheckersJumpValidator
import edu.austral.dissis.chess.checkers.validators.moves.CantMoveBackValidator
import edu.austral.dissis.chess.checkers.validators.moves.EmptySquareValidator
import edu.austral.dissis.chess.checkers.validators.moves.KingJumpValidator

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
                        // Normal diagonal movement (any distance, no jumps)
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),  // This ensures no pieces in the path
                                InsideBoardValidator(),
                                EmptySquareValidator()
                            )
                        ),
                        // Jump moves with captures
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                InsideBoardValidator(),
                                EmptySquareValidator(),
                                KingJumpValidator()  // Only for capturing moves
                            )
                        )
                    )
                )
            )
        )
    }
}
