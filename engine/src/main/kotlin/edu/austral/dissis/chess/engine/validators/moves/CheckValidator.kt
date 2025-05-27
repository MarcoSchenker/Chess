package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator
import javafx.geometry.Pos

class CheckValidator :Validator {
    override fun validate(movement: Movement, game: Game): Result {
        TODO("Not yet implemented")
    }
    private fun isInCheck(movement: Movement, game: Game): Boolean {
        val board = movement.board
        val piece = board.getPieceAt(movement.from)
        val pieceColor: PlayerColor = piece?.color ?: throw NoSuchElementException("No piece found")
        // make the movement and validate for check
        val newBoard = board.setPieceAt(movement, piece)
        return isCheck(newBoard, pieceColor, game)
    }

    fun isCheck(board: Board, color: PlayerColor, game: Game): Boolean {
        val kingPosition: Position = getKingPosition(board, color) ?: throw NoSuchElementException("No king found")
        if (color == PlayerColor.WHITE) {
            val enemyPiece =
        }
        val enemyPieces = board.getAllPiecesOfColor(color.opposite())
        for ((position, enemyPiece) in enemyPieces) {
            if (isAttackingKing(board, position, enemyPiece, kingPosition, game)) return true
        }
        return false
    }

    private fun isAttackingKing(game: Game, board: Board, from: Position, enemyPiece: Piece, kingPosition: Position): Boolean {
        val movement = Movement(from, kingPosition, board)
        val rules = game.pieceMovementsValidators[enemyPiece] ?: throw NoSuchElementException("No piece found")
        val result = rules.validate(movement, game)
        return (result is Valid) &&
                (NotEatingKingValidator().validate(movement, game) is Failure)
    }
}