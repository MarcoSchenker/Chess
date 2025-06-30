package edu.austral.dissis.checkers.moves

import edu.austral.dissis.checkers.turns.CheckersTurn
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.moves.Mover
import edu.austral.dissis.checkers.types.CheckersPieceName
import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Row
import kotlin.math.abs

class KingJumpMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        // Only handle KING pieces
        if (movingPiece.type != CheckersPieceName.KING) {
            return false
        }

        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        // Must be diagonal
        if (abs(colDiff) != abs(rowDiff)) {
            return false
        }

        // For capture moves, we need at least 2 squares
        if (abs(colDiff) < 2) {
            return false
        }

        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Check for exactly one enemy piece in the path
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        // We need to find an enemy piece, and land immediately after it
        var foundEnemy = false
        var enemyPosition = -1
        val distance = abs(colDiff)

        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                Column(checkCol),
                Row(checkRow)
            )

            val pieceAtPosition = game.board.getPieceAt(checkPosition)
            if (pieceAtPosition != null) {
                if (pieceAtPosition.color == movingPiece.color) {
                    return false // Can't jump over own pieces
                } else {
                    if (foundEnemy) {
                        return false // Can't jump over multiple pieces
                    }
                    foundEnemy = true
                    enemyPosition = i
                }
            }
        }

        // Must have found exactly one enemy and landed immediately after it
        return foundEnemy && distance == enemyPosition + 1
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        val newBoard = game.board.move(movement)

        // Find and remove the captured piece
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        // The captured piece is always one step before the landing position
        val capturedCol = movement.to.col.value - colStep
        val capturedRow = movement.to.row.value - rowStep
        val capturedPosition = Position(
            Column(capturedCol),
            Row(capturedRow)
        )

        val boardWithoutJumpedPiece = newBoard.removePiece(capturedPosition)

        // Check for additional jumps
        val newPiece = boardWithoutJumpedPiece.getPieceAt(movement.to) ?: error("No piece at new position")
        val gameWithUpdatedBoard = game.copy(
            boardWithoutJumpedPiece,
            game.turn,
            game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement)
        )

        return if (hasAvailableJump(gameWithUpdatedBoard, newPiece, movement.to)) {
            // If more jumps are available, keep the turn and restrict to this piece
            game.copy(
                boardWithoutJumpedPiece,
                (game.turn as CheckersTurn).restrictToPiece(newPiece),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        } else {
            // If no more jumps, switch turn
            game.copy(
                boardWithoutJumpedPiece,
                game.switchTurn(),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        }
    }

    private fun hasAvailableJump(game: Game, piece: edu.austral.dissis.common.board.Piece, position: Position): Boolean {
        // Check all four diagonal directions for potential jumps
        val directions = listOf(
            Pair(1, 1),   // Down-right
            Pair(1, -1),  // Down-left
            Pair(-1, 1),  // Up-right
            Pair(-1, -1)  // Up-left
        )

        for ((rowStep, colStep) in directions) {
            // For kings looking for jumps, we check multiple distances
            for (distance in 2..8) {
                val checkCol = position.col.value + (colStep * (distance - 1))
                val checkRow = position.row.value + (rowStep * (distance - 1))

                // Check if position is within board
                if (checkCol < 1 || checkCol > 8 || checkRow < 1 || checkRow > 8) {
                    break
                }

                val checkPosition = Position(
                    Column(checkCol),
                    Row(checkRow)
                )

                val pieceAtCheck = game.board.getPieceAt(checkPosition)

                // If found potential piece to jump
                if (pieceAtCheck != null && pieceAtCheck.color != piece.color) {
                    // Check if landing position is valid (immediately after the piece)
                    val landingCol = checkCol + colStep
                    val landingRow = checkRow + rowStep

                    if (landingCol < 1 || landingCol > 8 || landingRow < 1 || landingRow > 8) {
                        break
                    }

                    val landingPosition = Position(
                        Column(landingCol),
                        Row(landingRow)
                    )

                    // Check if landing position is empty
                    if (game.board.getPieceAt(landingPosition) == null) {
                        return true
                    }
                    break
                } else if (pieceAtCheck != null) {
                    // Found a piece of same color, cannot jump beyond
                    break
                }
            }
        }
        return false
    }
}