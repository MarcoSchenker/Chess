package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class KingJumpMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        // Only handle KING pieces
        if (movingPiece.type != CheckersPieceName.KING) {
            return false
        }

        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        // Must be diagonal with distance >= 2
        if (kotlin.math.abs(colDiff) != kotlin.math.abs(rowDiff) || kotlin.math.abs(colDiff) < 2) {
            return false
        }

        // Verify target is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Check if there's exactly one enemy piece in the path
        val distance = kotlin.math.abs(colDiff)
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        var enemyPieceCount = 0

        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.chess.common.board.Column(checkCol),
                edu.austral.dissis.chess.common.board.Row(checkRow)
            )

            val pieceAtPosition = game.board.getPieceAt(checkPosition)
            if (pieceAtPosition != null) {
                if (pieceAtPosition.color == movingPiece.color) {
                    return false // Can't jump over own pieces
                } else {
                    enemyPieceCount++
                    if (enemyPieceCount > 1) {
                        return false // Can't jump over multiple pieces
                    }
                }
            }
        }

        return enemyPieceCount == 1 // Must jump over exactly one enemy piece
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        // Move the piece
        val newBoard = game.board.move(movement)

        // Find and remove the jumped piece
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        val distance = kotlin.math.abs(colDiff)
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        var boardWithoutJumpedPiece = newBoard

        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.chess.common.board.Column(checkCol),
                edu.austral.dissis.chess.common.board.Row(checkRow)
            )

            val pieceAtPosition = boardWithoutJumpedPiece.getPieceAt(checkPosition)
            if (pieceAtPosition != null && pieceAtPosition.color != movingPiece.color) {
                boardWithoutJumpedPiece = boardWithoutJumpedPiece.removePiece(checkPosition)
                break // Only remove one piece
            }
        }

        // Check if there are more jumps available for this piece
        val newPiece = boardWithoutJumpedPiece.getPieceAt(movement.to) ?: error("No piece at new position")
        val gameWithUpdatedBoard = game.copy(
            boardWithoutJumpedPiece,
            game.turn,
            game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement)
        )

        return if (hasAvailableJump(gameWithUpdatedBoard, newPiece, movement.to)) {
            // If more jumps available, restrict turn to this piece (don't switch turns)
            game.copy(
                boardWithoutJumpedPiece,
                (game.turn as edu.austral.dissis.chess.checkers.turns.CheckersTurn).restrictToPiece(newPiece),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        } else {
            // If no more jumps available, switch turn as usual
            game.copy(
                boardWithoutJumpedPiece,
                game.switchTurn(),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        }
    }

    private fun hasAvailableJump(game: Game, piece: edu.austral.dissis.chess.common.board.Piece, position: Position): Boolean {
        // Kings can check in all four diagonal directions
        val directions = listOf(
            Triple(1, 1, game.board.rows.value),   // Down-right
            Triple(1, -1, game.board.rows.value),  // Down-left
            Triple(-1, 1, game.board.rows.value),  // Up-right
            Triple(-1, -1, game.board.rows.value)  // Up-left
        )

        for ((rowStep, colStep, maxDistance) in directions) {
            // Check each possible jump distance
            for (distance in 2..maxDistance) {
                val newCol = position.col.value + (colStep * distance)
                val newRow = position.row.value + (rowStep * distance)

                // Check if the target position is on the board
                if (newCol < 1 || newCol > 8 || newRow < 1 || newRow > 8) {
                    break // Out of bounds, try next direction
                }

                val to = Position(
                    edu.austral.dissis.chess.common.board.Column(newCol),
                    edu.austral.dissis.chess.common.board.Row(newRow)
                )

                val movement = Movement(position, to, game.board)
                if (canExecuteMove(game, movement)) {
                    return true
                }
            }
        }
        return false
    }
}