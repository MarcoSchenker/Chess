package edu.austral.dissis.common.game

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.game.result.FinishedGame
import edu.austral.dissis.common.game.result.GameResult
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.game.result.SameMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.moves.Mover
import edu.austral.dissis.common.result.Failure
import edu.austral.dissis.common.turns.Turn
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.common.validators.Validator
import edu.austral.dissis.common.validators.ending.EndGameValidator

class Game(
    val board : Board,
    val turn: Turn,
    val globalValidators : List<Validator>,
    val pieceMovementsValidators : Map<Piece, Validator>,
    val endGameValidators: List<EndGameValidator>,
    val movers : List<Mover>,
    val moveHistory: MoveHistory = MoveHistory(),
    private val previousStates: List<GameState> = listOf(),
    private val nextStates: List<GameState> = listOf()
) {
    data class GameState(
        val board: Board,
        val turn: Turn,
        val pieceMovementsValidators: Map<Piece, Validator>,
        val moveHistory: MoveHistory
    )

    fun move(movement: Movement): GameResult {
        if (endGameValidators.any { it.validate(movement, this) is FinishedGame }) {
            return FinishedGame(turn.oppositeColor())
        }
        for (validator in globalValidators) {
            val result = validator.validate(movement, this)
            if (result is Failure) {
                return SameMoveResult(result.message)
            }
        }
        for (mover in movers) {
            if (mover.canExecuteMove(this, movement)) {
                val newGame = mover.move(this, movement)

                if (newGame.endGameValidators.any { it.validate(movement, newGame) is FinishedGame }) {
                    return FinishedGame(newGame.turn.oppositeColor())
                }

                return NextMoveResult(newGame)
            }
        }
        return SameMoveResult("No valid mover found for this move")
    }

    fun moveWithHistory(movement: Movement): GameResult {
        val currentState = GameState(board, turn, pieceMovementsValidators, moveHistory)

        val result = move(movement)

        if (result is NextMoveResult) {
            // Limpio los redo y agrego el nuevo estado a los  undo
            return NextMoveResult(
                result.newGameResult.copy(
                    previousStates = previousStates + currentState,
                    nextStates = listOf() // Clear redo stack
                )
            )
        }
        return result
    }

    fun getCurrentTurn(): PlayerColor {
        return turn.currentColorTurn()
    }

    fun switchTurn(): Turn {
        return turn.next()
    }

    fun canUndo(): Boolean = previousStates.isNotEmpty()

    fun canRedo(): Boolean = nextStates.isNotEmpty()

    fun undo(): Game? {
        if (!canUndo()) return null

        val prevState = previousStates.last()
        val newPreviousStates = previousStates.dropLast(1)
        val currentState = GameState(board, turn, pieceMovementsValidators, moveHistory)

        return Game(
            prevState.board,
            prevState.turn,
            globalValidators,
            prevState.pieceMovementsValidators,
            endGameValidators,
            movers,
            prevState.moveHistory,
            newPreviousStates,
            nextStates + currentState
        )
    }

    fun redo(): Game? {
        if (!canRedo()) return null

        val nextState = nextStates.last()
        val newNextStates = nextStates.dropLast(1)
        val currentState = GameState(board, turn, pieceMovementsValidators, moveHistory)

        return Game(
            nextState.board,
            nextState.turn,
            globalValidators,
            nextState.pieceMovementsValidators,
            endGameValidators,
            movers,
            nextState.moveHistory,
            previousStates + currentState,
            newNextStates
        )
    }

    fun copy(
        board: Board = this.board,
        turn: Turn = this.turn,
        newPieceRules: Map<Piece, Validator> = this.pieceMovementsValidators,
        newMoveHistory: MoveHistory = this.moveHistory,
        previousStates: List<GameState> = this.previousStates,
        nextStates: List<GameState> = this.nextStates
    ): Game = Game(
        board,
        turn,
        globalValidators,
        newPieceRules,
        endGameValidators,
        movers,
        newMoveHistory,
        previousStates,
        nextStates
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