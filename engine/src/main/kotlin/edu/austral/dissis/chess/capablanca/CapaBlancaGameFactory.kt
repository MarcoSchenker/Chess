package edu.austral.dissis.chess.capablanca

import edu.austral.dissis.chess.classic.ClassicChessRules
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
import edu.austral.dissis.chess.validators.turns.TurnValidator
import edu.austral.dissis.common.turns.Turn
import edu.austral.dissis.common.validators.operators.AndValidator

class CapaBlancaGameFactory(
    private val capaBlancaChessBoardFactory: CapaBlancaChessBoardFactory,
    private val capaBlancaChessRules: CapaBlancaChessRules,
    private val classicChessRules: ClassicChessRules
) : GameFactory {
    override fun createGame(): Game {
        val board = capaBlancaChessBoardFactory.createBoard(8, 10)
        val turnType = ClassicChessTurn()
        val gameValidations = listOf(
            InsideBoardValidator(),
            NotEatingSameColorValidator(),
            CanMakeMoveValidator(),
            CheckValidator(),
            TurnValidator()
        )
        val pieceRules = assignRules(board)
        val endGameConditions = listOf(CheckMateValidator())
        val movers = listOf(
            CastlingMover(),
            PromotionMover(PieceName.QUEEN, classicChessRules.queenRules()),
            ClassicChessMover(),
            EnPassantMover(),
        )
        val moveHistory = MoveHistory()

        return Game(board, turnType, gameValidations, pieceRules, endGameConditions, movers, moveHistory)
    }

    private fun assignRules(board: Board): Map<Piece, AndValidator> {
        val validatorsMap = mutableMapOf<Piece, AndValidator>()
        val pieces = board.pieces.values.toList()

        for (piece in pieces) {
            val rules = capaBlancaChessRules.createRules(piece.type)
            validatorsMap[piece] = rules
        }
        return validatorsMap
    }
}