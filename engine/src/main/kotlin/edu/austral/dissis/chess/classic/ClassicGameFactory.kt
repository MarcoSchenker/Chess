package edu.austral.dissis.chess.classic

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.factory.GameFactory
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.MoveHistory
import edu.austral.dissis.chess.moves.CastlingMover
import edu.austral.dissis.chess.moves.ClassicChessMover
import edu.austral.dissis.chess.moves.EnPassantMover
import edu.austral.dissis.chess.moves.PromotionMover
import edu.austral.dissis.chess.turns.ClassicChessTurn
import edu.austral.dissis.chess.types.PieceName
import edu.austral.dissis.chess.validators.ending.CheckMateValidator
import edu.austral.dissis.chess.validators.moves.CanMakeMoveValidator
import edu.austral.dissis.chess.validators.moves.CheckValidator
import edu.austral.dissis.chess.validators.moves.InsideBoardValidator
import edu.austral.dissis.chess.validators.moves.NotEatingSameColorValidator
import edu.austral.dissis.common.validators.operators.AndValidator

class ClassicGameFactory(val classicChessBoardFactory: ClassicChessBoardFactory,
                         val classicChessRules: ClassicChessRules
) : GameFactory {
    override fun createGame(): Game {
        val board = classicChessBoardFactory.createBoard(8, 8)
        val turnTupe = ClassicChessTurn()
        val classicValidations = listOf(InsideBoardValidator(),
                                        NotEatingSameColorValidator(),
                                        CanMakeMoveValidator(),
                                        CheckValidator()) // Capaz falta alguno, por ahora así
        val pieceRules = assignRules(board)
        val endGameConditions = listOf(CheckMateValidator())
        val movers = listOf(CastlingMover(), PromotionMover(PieceName.QUEEN, classicChessRules.queenRules()),
                            ClassicChessMover(), EnPassantMover())
        val moveHistory = MoveHistory()
        return Game(board, turnTupe, classicValidations, pieceRules, endGameConditions, movers, moveHistory)
    }

    override fun assignRules(board: Board): Map<Piece, AndValidator> {
        val validatorsMap = mutableMapOf<Piece, AndValidator>()
        val pieces = board.pieces.values.toList()

        for (piece in pieces) {
            val rules = classicChessRules.createRules(piece.type)
            validatorsMap[piece] = rules
        }
        return validatorsMap
    }

    fun createGameWithTestBoard(customBoard: Board): Game {
        val turnType = ClassicChessTurn()
        val gameValidations = listOf(
            InsideBoardValidator(),
            NotEatingSameColorValidator(),
            CanMakeMoveValidator(),
            CheckValidator()
        )
        val pieceRules = assignRules(customBoard)
        val endGameConditions = listOf(CheckMateValidator())
        val movers = listOf(
            CastlingMover(),
            PromotionMover(PieceName.QUEEN, classicChessRules.queenRules()),
            ClassicChessMover(),
            EnPassantMover()
        )
        val moveHistory = MoveHistory()

        return Game(customBoard, turnType, gameValidations, pieceRules, endGameConditions, movers, moveHistory)
    }
}
