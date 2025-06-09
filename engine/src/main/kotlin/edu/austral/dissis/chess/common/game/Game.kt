package edu.austral.dissis.chess.common.game

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.game.result.FinishedGame
import edu.austral.dissis.chess.common.game.result.GameResult
import edu.austral.dissis.chess.common.game.result.NextMoveResult
import edu.austral.dissis.chess.common.game.result.SameMoveResult
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.turns.Turn
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.common.validators.Validator
import edu.austral.dissis.chess.engine.validators.ending.EndGameValidator

class Game(
    val board : Board,
    val turn: Turn,
    val globalValidators : List<Validator>,
    val pieceMovementsValidators : Map<Piece, Validator>,
    val endGameValidators: List<EndGameValidator>,
    val movers : List<Mover>,
    val moveHistory: MoveHistory = MoveHistory()
) {
    fun move(movement: Movement): GameResult {
        // Check if the game is already over
        if (endGameValidators.any { it.validate(movement, this) is FinishedGame }) {
            return FinishedGame(turn.oppositeColor())
        }

        // Validate the move using global validators
        for (validator in globalValidators) {
            val result = validator.validate(movement, this)
            if (result is Failure) {
                return SameMoveResult(result.message)
            }
        }

        // Ejecución del movimiento con su respectivo mover
        for (mover in movers) {
            if (mover.canExecuteMove(this, movement)) {
                val newGame = mover.move(this, movement)

                // Check si ya se termino
                if (newGame.endGameValidators.any { it.validate(movement, newGame) is FinishedGame }) {
                    return FinishedGame(newGame.turn.oppositeColor())
                    // Tengo que poner el opposite porque el Mover ya me hace el switch turn
                }

                return NextMoveResult(newGame)
            }
        }

        return SameMoveResult("No valid mover found for this move")
    }

    fun getCurrentTurn(): PlayerColor {
        return turn.currentColorTurn()
    }
    fun switchTurn(): Turn {
        return turn.next()
    }    fun copy(board: Board, turn: Turn, newPieceRules: Map<Piece, Validator>, newMoveHistory: MoveHistory = moveHistory): Game = Game(
        board,
        turn,
        globalValidators,
        newPieceRules,
        endGameValidators,
        movers,
        newMoveHistory
    )

    fun newPiecesValidatorMap(newBoard: Board, movement: Movement): Map<Piece, Validator> {
        val oldPiece = board.getPieceAt(movement.from) ?: error("No piece found at the from position")
        val newPiece = newBoard.getPieceAt(movement.to)
        val newPieceMovementsValidators = pieceMovementsValidators.toMutableMap()
        if (newPiece != null) {
            newPieceMovementsValidators.remove(oldPiece)
            if (newPiece.type == oldPiece.type) {
                newPieceMovementsValidators[newPiece] = pieceMovementsValidators[oldPiece] ?: error("No rules found for the old piece")
                return newPieceMovementsValidators
            }
        }
        return newPieceMovementsValidators
    }
}