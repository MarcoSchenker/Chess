package edu.austral.dissis.chess.engine

import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.chess.test.TestBoard
import edu.austral.dissis.chess.test.TestPiece
import edu.austral.dissis.chess.test.TestPosition
import edu.austral.dissis.chess.test.TestSize
import edu.austral.dissis.chess.types.PieceName
import edu.austral.dissis.common.board.*
import edu.austral.dissis.common.board.Position as EnginePosition
import edu.austral.dissis.common.types.PlayerColor as EnginePlayerColor
import edu.austral.dissis.ui.ClassicChessEngine

class ChessAdapter {

    fun adaptPosition(testPosition: TestPosition): EnginePosition {
        return EnginePosition(Column(testPosition.col), Row(testPosition.row))
    }

    fun adaptPositionToGui(testPosition: TestPosition): Position {
        return Position(testPosition.row, testPosition.col)
    }

    fun convertTestBoardToEngineBoard(testBoard: TestBoard): Board {
        val pieces = mutableMapOf<EnginePosition, Piece>()

        for ((testPos, testPiece) in testBoard.pieces) {
            val position = adaptPosition(testPos)
            val playerColor = if (testPiece.playerColorSymbol == 'W') EnginePlayerColor.WHITE
            else EnginePlayerColor.BLACK

            val pieceType = when (testPiece.pieceTypeSymbol) {
                'P' -> PieceName.PAWN
                'R' -> PieceName.ROOK
                'N' -> PieceName.KNIGHT
                'B' -> PieceName.BISHOP
                'Q' -> PieceName.QUEEN
                'K' -> PieceName.KING
                else -> throw IllegalArgumentException("Unknown piece type: ${testPiece.pieceTypeSymbol}")
            }

            val pieceId = "${pieceType.toString().lowercase()}_${position}"
            pieces[position] = Piece(playerColor, pieceType, pieceId)
        }

        return Board(
            Row(8),
            Column(8),
            pieces
        )
    }

    fun createEngineFromTestBoard(testBoard: TestBoard): ClassicChessEngine {
        val board = convertTestBoardToEngineBoard(testBoard)
        return ClassicChessEngine(board)
    }

    fun adaptToTestBoard(engine: ClassicChessEngine): TestBoard {
        val gameState = engine.getBoard()
        val pieces = gameState.pieces

        val testPieces = mutableMapOf<TestPosition, TestPiece>()

        for (piece in pieces) {
            val testPosition = TestPosition(piece.position.column, piece.position.row)

            val pieceTypeStr = piece.pieceId.split("_")[0]
            val pieceType = when (pieceTypeStr) {
                "pawn" -> 'P'
                "rook" -> 'R'
                "knight" -> 'N'
                "bishop" -> 'B'
                "queen" -> 'Q'
                "king" -> 'K'
                else -> throw IllegalArgumentException("Unknown piece type: $pieceTypeStr")
            }

            val pieceColor = if (piece.color == PlayerColor.WHITE) 'W' else 'B'
            val testPiece = TestPiece(pieceType, pieceColor)

            testPieces[testPosition] = testPiece
        }

        return TestBoard(TestSize(8, 8), testPieces)
    }

    fun applyMove(engine: ClassicChessEngine, from: TestPosition, to: TestPosition): MoveResult {
        val fromPos = adaptPositionToGui(from)
        val toPos = adaptPositionToGui(to)
        val move = Move(fromPos, toPos)
        return engine.applyMove(move)
    }
}