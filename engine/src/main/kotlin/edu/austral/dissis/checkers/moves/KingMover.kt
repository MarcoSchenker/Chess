package edu.austral.dissis.checkers.moves

import edu.austral.dissis.checkers.turns.CheckersTurn
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.moves.Mover
import edu.austral.dissis.checkers.types.CheckersPieceName
import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Piece
import edu.austral.dissis.common.board.Row
import kotlin.math.abs

class KingMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        if (movingPiece.type != CheckersPieceName.KING) {
            return false
        }

        if (game.turn is CheckersTurn) {
            val turn = game.turn as CheckersTurn

            if (turn.restrictedPiece != null) {
                if (turn.restrictedPiece.id != movingPiece.id) {
                    return false
                }
                if (hasAvailableJump(game, movingPiece, movement.from)) {
                    return false
                }
            } else {
                val currentPlayerPieces = game.board.pieces.filter { (_, piece) ->
                    piece.color == game.turn.currentColorTurn()
                }
                if (currentPlayerPieces.any { (pos, piece) ->
                        hasAvailableJump(game, piece, pos)
                    }) {
                    return false
                }
            }
        }

        // Check if target square is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        if (abs(colDiff) != abs(rowDiff)) {
            return false
        }

        val distance = abs(colDiff)
        if (distance > 1) {
            val colStep = if (colDiff > 0) 1 else -1
            val rowStep = if (rowDiff > 0) 1 else -1

            for (i in 1 until distance) {
                val checkCol = movement.from.col.value + (i * colStep)
                val checkRow = movement.from.row.value + (i * rowStep)
                val checkPosition = Position(
                    Column(checkCol),
                    Row(checkRow)
                )

                if (game.board.getPieceAt(checkPosition) != null) {
                    return false // Path blocked
                }
            }
        }

        return true
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        val newBoard = game.board.move(movement)

        return game.copy(
            newBoard,
            game.switchTurn(),
            game.newPiecesValidatorMap(newBoard, movement),
            newMoveHistory
        )
    }

    // Helper method to check if a piece has available jump moves
    private fun hasAvailableJump(game: Game, piece: Piece, position: Position): Boolean {
        // Only check for King pieces
        if (piece.type != CheckersPieceName.KING) {
            return false
        }

        // Check in all four diagonal directions
        val directions = listOf(
            Triple(1, 1, 8),   // Down-right
            Triple(1, -1, 8),  // Down-left
            Triple(-1, 1, 8),  // Up-right
            Triple(-1, -1, 8)  // Up-left
        )

        for ((rowStep, colStep, maxDistance) in directions) {
            // Check each possible jump distance
            for (distance in 2..maxDistance) {
                val newCol = position.col.value + (colStep * distance)
                val newRow = position.row.value + (rowStep * distance)

                // Check if the target position is on the board
                if (newCol < 1 || newCol > game.board.columns.value || newRow < 1 || newRow > game.board.rows.value) {
                    break // Out of bounds, try next direction
                }

                val to = Position(
                    Column(newCol),
                    Row(newRow)
                )

                val movement = Movement(position, to, game.board)
                if (KingJumpMover().canExecuteMove(game, movement)) {
                    return true
                }
            }
        }
        return false
    }
}