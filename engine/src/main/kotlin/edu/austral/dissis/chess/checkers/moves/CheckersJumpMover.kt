package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Piece

class CheckersJumpMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        // Only handle jumps (2-step diagonal moves)
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value

        if (kotlin.math.abs(colDiff) != 2 || kotlin.math.abs(rowDiff) != 2) {
            return false
        }

        // Verify target is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Find the middle position (the piece being jumped over)
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            edu.austral.dissis.chess.common.board.Column(middleCol),
            edu.austral.dissis.chess.common.board.Row(middleRow)
        )

        val jumpedPiece = game.board.getPieceAt(middlePosition) ?: return false

        // Verify the jumped piece is of opposite color
        return jumpedPiece.color != movingPiece.color
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        // Find the middle position (the piece being jumped over)
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            edu.austral.dissis.chess.common.board.Column(middleCol),
            edu.austral.dissis.chess.common.board.Row(middleRow)
        )

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        // Move the piece
        val newBoard = game.board.move(movement)

        // Remove the jumped piece
        val boardWithoutJumpedPiece = newBoard.removePiece(middlePosition)

        // Check if promotion is needed after the jump
        val finalBoard: Board
        val newValidatorsMap: Map<Piece, edu.austral.dissis.chess.common.validators.Validator>

        if (shouldPromote(movingPiece, movement)) {
            val promotedPiece = edu.austral.dissis.chess.common.board.Piece(
                movingPiece.color,
                CheckersPieceName.KING,
                movingPiece.id
            )
            finalBoard = boardWithoutJumpedPiece.removePiece(movement.to).addPiece(movement.to, promotedPiece)

            // Create proper validators map with KING rules for the promoted piece
            val validatorsMap = game.pieceMovementsValidators.toMutableMap()
            validatorsMap.remove(movingPiece)
            validatorsMap[promotedPiece] = edu.austral.dissis.chess.checkers.classic.CheckersRules().kingRules()
            newValidatorsMap = validatorsMap
        } else {
            finalBoard = boardWithoutJumpedPiece
            newValidatorsMap = game.newPiecesValidatorMap(finalBoard, movement)
        }

        // Get the piece at the new position (might be promoted)
        val newPiece = finalBoard.getPieceAt(movement.to) ?: error("No piece at new position")

        // Check if there are more jumps available for this piece
        val gameWithUpdatedBoard = game.copy(finalBoard, game.turn, newValidatorsMap)

        return if (hasAvailableJump(gameWithUpdatedBoard, newPiece, movement.to)) {
            // If more jumps available, restrict turn to this piece (don't switch turns)
            game.copy(
                finalBoard,
                (game.turn as edu.austral.dissis.chess.checkers.turns.CheckersTurn).restrictToPiece(newPiece),
                newValidatorsMap,
                newMoveHistory
            )
        } else {
            // If no more jumps available, switch turn as usual
            game.copy(
                finalBoard,
                game.switchTurn(),
                newValidatorsMap,
                newMoveHistory
            )
        }
    }

    private fun shouldPromote(piece: Piece, movement: Movement): Boolean {
        // Only promote MAN pieces
        if (piece.type != CheckersPieceName.MAN) {
            return false
        }

        // Check if the piece reaches the opposite end of the board
        val targetRow = movement.to.row.value

        return when (piece.color) {
            edu.austral.dissis.chess.common.types.PlayerColor.WHITE -> targetRow == 1 // White reaches the top
            edu.austral.dissis.chess.common.types.PlayerColor.BLACK -> targetRow == 8 // Black reaches the bottom
        }
    }

    private fun hasAvailableJump(game: Game, piece: Piece, position: Position): Boolean {
        // Define jump directions based on piece type
        val directions = if (piece.type == CheckersPieceName.KING) {
            // Kings can jump in all four diagonal directions
            listOf(Pair(2, 2), Pair(2, -2), Pair(-2, 2), Pair(-2, -2))
        } else {
            // MAN pieces can only jump forward based on color
            when (piece.color) {
                edu.austral.dissis.chess.common.types.PlayerColor.WHITE -> {
                    // White pieces move "up" (decreasing row)
                    listOf(Pair(-2, 2), Pair(-2, -2))
                }
                edu.austral.dissis.chess.common.types.PlayerColor.BLACK -> {
                    // Black pieces move "down" (increasing row)
                    listOf(Pair(2, 2), Pair(2, -2))
                }
            }
        }

        for ((dr, dc) in directions) {
            // Check if the potential position is on the board
            val newCol = position.col.value + dc
            val newRow = position.row.value + dr
            if (newCol < 1 || newCol > 8 || newRow < 1 || newRow > 8) {
                continue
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
        return false
    }
}