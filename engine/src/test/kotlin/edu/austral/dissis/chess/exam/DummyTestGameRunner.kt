package edu.austral.dissis.chess.engine.exam

import edu.austral.dissis.chess.engine.ChessAdapter
import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.chess.test.TestBoard
import edu.austral.dissis.chess.test.TestPiece
import edu.austral.dissis.chess.test.TestPosition
import edu.austral.dissis.chess.test.TestSize
import edu.austral.dissis.chess.test.game.*
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.GameResult
import edu.austral.dissis.ui.ClassicChessEngine

class DummyTestGameRunner : TestGameRunner {
    private var engine: ClassicChessEngine = ClassicChessEngine()
    private val adapter: ChessAdapter = ChessAdapter()

    override fun executeMove(from: TestPosition, to: TestPosition): TestMoveResult {
        try {
            // Use adapter to apply move
            val result = adapter.applyMove(engine, from, to)

            return when (result) {
                is NewGameState -> TestMoveSuccess(this)
                is GameOver -> {
                    val finalBoard = getBoard()
                    when (result.winner) {
                        PlayerColor.WHITE -> WhiteCheckMate(finalBoard)
                        PlayerColor.BLACK -> BlackCheckMate(finalBoard)
                    }
                }
                is InvalidMove -> TestMoveFailure(getBoard())
                else -> TestMoveFailure(getBoard())
            }
        } catch (e: Exception) {
            return TestMoveFailure(getBoard())
        }
    }

    override fun getBoard(): TestBoard {
        // Use adapter to get test board
        val currentState = engine.getBoard()
        val testPieces = mutableMapOf<TestPosition, TestPiece>()

        // Convert the pieces from the engine to test pieces
        for (piece in currentState.pieces) {
            val testPosition = TestPosition(piece.position.row, piece.position.column)
            val pieceType = getPieceCode(piece)
            val pieceColor = if (piece.color == PlayerColor.WHITE) 'W' else 'B'
            val testPiece = TestPiece(pieceType, pieceColor)
            testPieces[testPosition] = testPiece
        }

        return TestBoard(TestSize(8, 8), testPieces)
    }
//    private fun getResultBoard(result : MoveResult) : TestBoard {
//        val currentState = result.getBoard()
//
//        val testPieces = mutableMapOf<TestPosition, TestPiece>()
//
//        // Convert the pieces from the engine to test pieces
//        for (piece in currentState.pieces) {
//            val testPosition = TestPosition(piece.position.row, piece.position.column)
//            val pieceType = getPieceCode(piece)
//            val pieceColor = if (piece.color == PlayerColor.WHITE) 'W' else 'B'
//            val testPiece = TestPiece(pieceType, pieceColor)
//            testPieces[testPosition] = testPiece
//        }
//
//        return TestBoard(TestSize(8, 8), testPieces)
//
//    }
    override fun redo(): TestMoveResult {
        return try {
            engine.redo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    override fun undo(): TestMoveResult {
        return try {
            engine.undo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    private fun getPieceCode(piece: ChessPiece): Char {
        return when(piece.pieceId) {
            "pawn" -> 'P'
            "rook" -> 'R'
            "knight" -> 'N'
            "bishop" -> 'B'
            "queen" -> 'Q'
            "king" -> 'K'
            else -> '?'
        }
    }

    override fun withBoard(board: TestBoard): TestGameRunner {
        val newRunner = DummyTestGameRunner()
        newRunner.engine = adapter.createEngineFromTestBoard(board)
        return newRunner
    }
}