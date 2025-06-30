package edu.austral.dissis.chess.classic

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

class ClassicChessRules : RulesFactory {
    override fun createRules(name: PieceType): AndValidator {
        return when (name) {
            PieceName.PAWN -> pawnRules()
            PieceName.QUEEN -> queenRules()
            PieceName.KNIGHT -> knightRules()
            PieceName.BISHOP -> bishopRules()
            PieceName.ROOK -> rookRules()
            PieceName.KING -> kingRules()
            else -> throw IllegalArgumentException("Unknown piece name: $name")
        }
    }
    fun pawnRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        AndValidator(
                            listOf(
                                VerticalValidator(),
                                VerticalObstacleValidator(),
                                CantMoveBackValidator(),
                                EmptySquareValidator(),
                                MoveQuantityValidator(0),
                                StepValidator(2),
                                InsideBoardValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                VerticalValidator(),
                                VerticalObstacleValidator(),
                                CantMoveBackValidator(),
                                EmptySquareValidator(),
                                StepValidator(1),
                                InsideBoardValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                StepValidator(1),
                                InsideBoardValidator(),
                                CantMoveBackValidator(),
                                EnPassantValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                StepValidator(1),
                                InsideBoardValidator(),
                                NotEatingSameColorValidator(),
                                CantMoveBackValidator(),
                                EatingValidator()
                            )
                        )
                    )
                )
            )
        )
    }

    fun queenRules() : AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        AndValidator(
                            listOf(
                                VerticalValidator(),
                                VerticalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()

                            )
                        ),
                        AndValidator(
                            listOf(
                                HorizontalValidator(),
                                HorizontalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        )
                    )
                )
            )
        )
    }

    fun knightRules() : AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                       AndValidator(
                           listOf(
                               HorseLikeValidator(),
                               InsideBoardValidator(),
                               NotEatingSameColorValidator()
                        )
                    )
                )
            )
            )
        )
    }

    fun bishopRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        AndValidator(
                            listOf(
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        )
                    )
                )
            )
        )
    }

    fun rookRules(): AndValidator {
        return AndValidator(
            listOf(
                OrValidator(
                    listOf(
                        AndValidator(
                            listOf(
                                VerticalValidator(),
                                VerticalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                HorizontalValidator(),
                                HorizontalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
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
                    listOf(                        AndValidator(
                            listOf(
                                StepValidator(1),
                                VerticalValidator(),
                                VerticalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        ),                        AndValidator(
                            listOf(
                                StepValidator(1),
                                HorizontalValidator(),
                                HorizontalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        ),                        AndValidator(
                            listOf(
                                StepValidator(1),
                                DiagonalValidator(),
                                DiagonalObstacleValidator(),
                                NotEatingSameColorValidator(),
                                InsideBoardValidator()
                            )
                        ),
                        AndValidator(
                            listOf(
                                HorizontalValidator(),
                                CastlingValidator(),
                                StepValidator(2) // No pongo los otros validators porque se que me van a cumplir si hago castling
                            )
                        )
                    )
                )
            )
        )
    }

}