package edu.austral.dissis.chess.engine.classic

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.factory.GameFactory
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.MoveHistory
import edu.austral.dissis.chess.engine.moves.CastlingMover
import edu.austral.dissis.chess.engine.moves.ClassicChessMover
import edu.austral.dissis.chess.engine.moves.EnPassantMover
import edu.austral.dissis.chess.engine.moves.PromotionMover
import edu.austral.dissis.chess.engine.turns.ClassicChessTurn
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.validators.ending.CheckMateValidator
import edu.austral.dissis.chess.engine.validators.moves.CanMakeMoveValidator
import edu.austral.dissis.chess.engine.validators.moves.CheckValidator
import edu.austral.dissis.chess.engine.validators.moves.InsideBoardValidator
import edu.austral.dissis.chess.engine.validators.moves.NotEatingSameColorValidator
import edu.austral.dissis.chess.engine.validators.operators.AndValidator
import edu.austral.dissis.chess.engine.validators.turns.TurnValidator

class ClassicGameFactory(val classicChessBoardFactory: ClassicChessBoardFactory,
                         val classicChessRules: ClassicChessRules) : GameFactory {
    override fun createGame(): Game {
        val board = classicChessBoardFactory.createBoard(8, 8)
        val turnTupe = ClassicChessTurn()
        val classicValidations = listOf(InsideBoardValidator(),
                                        NotEatingSameColorValidator(),
                                        TurnValidator(),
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
}
