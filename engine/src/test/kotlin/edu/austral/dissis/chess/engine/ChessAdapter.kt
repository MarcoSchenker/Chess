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
        // Test coordinates to engine coordinates - SWAP row and column
        return EnginePosition(Column(testPosition.row), Row(testPosition.col))
    }

    fun adaptPositionToGui(testPosition: TestPosition): Position {
        // TestPosition to GUI Position - SWAP row and column
        return Position(testPosition.col, testPosition.row)
    }

    fun convertTestBoardToEngineBoard(testBoard: TestBoard): Board {
        val pieces = mutableMapOf<EnginePosition, Piece>()

        for ((testPos, testPiece) in testBoard.pieces) {
            val position = adaptPosition(testPos)
            val playerColor = if (testPiece.playerColorSymbol == 'W') EnginePlayerColor.WHITE else EnginePlayerColor.BLACK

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
            // SWAP row and column when converting to TestPosition
            val testPosition = TestPosition(piece.position.row, piece.position.column)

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
        // SWAP row and column when creating Move positions
        val fromPos = Position(from.col, from.row)
        val toPos = Position(to.col, to.row)
        val move = Move(fromPos, toPos)

        return engine.applyMove(move)
    }
}