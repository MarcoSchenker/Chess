package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Row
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

        if (abs(colDiff) != abs(rowDiff) || abs(colDiff) < 2) {
            return false
        }

        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Chequear si hay exactamente una pieza enemiga saltada
        val distance = abs(colDiff)
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1

        var enemyPieceCount = 0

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
                    enemyPieceCount++
                    if (enemyPieceCount > 1) {
                        return false // Can't jump over multiple pieces
                    }
                }
            }
        }

        return enemyPieceCount == 1 // Solo debe haber una pieza enemiga para saltar
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        val newBoard = game.board.move(movement)

        // Remover la pieza saltada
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
                Column(checkCol),
                Row(checkRow)
            )

            val pieceAtPosition = boardWithoutJumpedPiece.getPieceAt(checkPosition)
            if (pieceAtPosition != null && pieceAtPosition.color != movingPiece.color) {
                boardWithoutJumpedPiece = boardWithoutJumpedPiece.removePiece(checkPosition)
                break // Only remove one piece
            }
        }

        // Chequeo si hay más saltos disponibles
        val newPiece = boardWithoutJumpedPiece.getPieceAt(movement.to) ?: error("No piece at new position")
        val gameWithUpdatedBoard = game.copy(
            boardWithoutJumpedPiece,
            game.turn,
            game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement)
        )

        return if (hasAvailableJump(gameWithUpdatedBoard, newPiece, movement.to)) {
            // Si hay más saltos disponibles, mantengo el turno y restrinjo la pieza
            game.copy(
                boardWithoutJumpedPiece,
                (game.turn as edu.austral.dissis.chess.checkers.turns.CheckersTurn).restrictToPiece(newPiece),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        } else {
            // Si no hay más saltos, cambio de turno
            game.copy(
                boardWithoutJumpedPiece,
                game.switchTurn(),
                game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement),
                newMoveHistory
            )
        }
    }

    private fun hasAvailableJump(game: Game, piece: edu.austral.dissis.chess.common.board.Piece, position: Position): Boolean {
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

                // Check si la nueva posición está dentro del tablero
                if (newCol < 1 || newCol > 8 || newRow < 1 || newRow > 8) {
                    break
                }

                val to = Position(
                    Column(newCol),
                    Row(newRow)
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