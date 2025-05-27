package edu.austral.dissis.chess.engine.game

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.game.result.GameResult
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.moves.Mover
import edu.austral.dissis.chess.engine.turns.Turn
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator

class Game(
    val board : Board,
    val turn: Turn,
    val rulesValidators : List<Validator>,
    val pieceMovementsValidators : Map<Piece, Validator>,
    val endGameValidators: List<Validator>,
    val movers : List<Mover>
) {
    private var turnNumber : Int = 0
    fun move(movement: Movement): GameResult {
        TODO("Implement the move logic")
    }

    fun getCurrentTurn(): PlayerColor {
        return turn.getCurrentTurn()
    }
    fun switchTurn(): Turn {
        return turn.next()
    }
    fun copy(board: Board, turn: Turn, newPieceRules: Map<Piece, Validator>): Game = Game(
        board,
        turn,
        rulesValidators,
        newPieceRules,
        endGameValidators,
        movers
    )

    fun newPiecesValidatorMap(newBoard: Board, movement: Movement): Map<Piece, Validator> {
        val oldPiece = board.getPieceAt(movement.from) ?: error("No piece found at the source position")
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