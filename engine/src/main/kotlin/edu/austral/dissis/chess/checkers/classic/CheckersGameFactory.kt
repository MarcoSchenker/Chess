package edu.austral.dissis.chess.checkers.classic

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.factory.GameFactory
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.MoveHistory
import edu.austral.dissis.chess.checkers.moves.CheckersJumpMover
import edu.austral.dissis.chess.checkers.moves.CheckersMover
import edu.austral.dissis.chess.checkers.moves.CheckersPromotionMover
import edu.austral.dissis.chess.checkers.moves.KingJumpMover
import edu.austral.dissis.chess.checkers.moves.KingMover
import edu.austral.dissis.chess.checkers.turns.CheckersTurn
import edu.austral.dissis.chess.checkers.validators.ending.CheckersEndGameValidator
import edu.austral.dissis.chess.checkers.validators.moves.CheckersJumpValidator
import edu.austral.dissis.chess.engine.validators.moves.InsideBoardValidator
import edu.austral.dissis.chess.engine.validators.moves.NotEatingSameColorValidator
import edu.austral.dissis.chess.engine.validators.moves.CanMakeMoveValidator
import edu.austral.dissis.chess.common.validators.operators.AndValidator
import edu.austral.dissis.chess.engine.validators.turns.TurnValidator

class CheckersGameFactory(
    val checkersBoardFactory: CheckersBoardFactory,
    val checkersRules: CheckersRules
) : GameFactory {
    
    override fun createGame(): Game {
        val board = checkersBoardFactory.createBoard(8, 8)
        val turnType = CheckersTurn()
        val checkersValidations = listOf(
            InsideBoardValidator(),
            NotEatingSameColorValidator(),
            TurnValidator(),
            CanMakeMoveValidator(),
            CheckersJumpValidator()
        )
        val pieceRules = assignRules(board)
        val endGameConditions = listOf(CheckersEndGameValidator())
        val movers = listOf(
            KingJumpMover(),
            CheckersJumpMover(),
            CheckersPromotionMover(),
            KingMover(),
            CheckersMover()
        )
        val moveHistory = MoveHistory()
        
        return Game(
            board, 
            turnType, 
            checkersValidations, 
            pieceRules, 
            endGameConditions, 
            movers, 
            moveHistory
        )
    }

    override fun assignRules(board: Board): Map<Piece, AndValidator> {
        val validatorsMap = mutableMapOf<Piece, AndValidator>()
        val pieces = board.pieces.values.toList()

        for (piece in pieces) {
            val rules = checkersRules.createRules(piece.type)
            validatorsMap[piece] = rules
        }
        return validatorsMap
    }
}

