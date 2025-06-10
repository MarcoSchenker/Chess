package edu.austral.dissis.chess.engine.exam

import edu.austral.dissis.chess.test.TestBoard
import edu.austral.dissis.chess.test.TestPiece
import edu.austral.dissis.chess.test.TestPosition
import edu.austral.dissis.chess.test.TestSize
import edu.austral.dissis.chess.test.game.*
import edu.austral.dissis.chess.ui.ClassicCheckersEngine
import edu.austral.dissis.chess.gui.*

class CheckersTestGameRunner(private val customBoard: TestBoard? = null) : TestGameRunner {
    private val engine: ClassicCheckersEngine = ClassicCheckersEngine()
    
    override fun executeMove(from: TestPosition, to: TestPosition): TestMoveResult {
        try {
            println("DEBUG: Executing checkers move from ${from.col}${from.row} to ${to.col}${to.row}")
            
            val fromPos = Position(from.row, from.col)
            val toPos = Position(to.row, to.col)
            val move = Move(fromPos, toPos)
            
            val result = engine.applyMove(move)
            println("DEBUG: Move result: $result")
            
            return when (result) {
                is NewGameState -> {
                    println("DEBUG: Move successful")
                    TestMoveSuccess(this)
                }
                is GameOver -> {
                    println("DEBUG: Game over, winner: ${result.winner}")
                    val finalBoard = getBoard()
                    when (result.winner) {
                        PlayerColor.WHITE -> WhiteCheckMate(finalBoard)
                        PlayerColor.BLACK -> BlackCheckMate(finalBoard)
                    }
                }
                is InvalidMove -> {
                    println("DEBUG: Invalid move: ${result.reason}")
                    TestMoveFailure(getBoard())
                }
                else -> {
                    println("DEBUG: Unknown result type: $result")
                    TestMoveFailure(getBoard())
                }
            }
        } catch (e: Exception) {
            println("DEBUG: Exception during checkers move: ${e.message}")
            e.printStackTrace()
            return TestMoveFailure(getBoard())
        }
    }

    override fun getBoard(): TestBoard {
        // Get current game state from the engine
        val currentState = engine.getBoard()
        
        val testPieces = mutableMapOf<TestPosition, TestPiece>()
        
        for (piece in currentState.pieces) {
            val testPosition = TestPosition(piece.position.column, piece.position.row)
            // Convert checkers piece types (man, king)
            val pieceType = when (piece.pieceId.split("_")[1].lowercase()) {
                "man" -> "man"
                "king" -> "king" 
                else -> piece.pieceId.split("_")[1].lowercase()
            }
            val pieceColor = if (piece.color == PlayerColor.WHITE) "white" else "black"
            val testPiece = TestPiece(pieceType, pieceColor)
            testPieces[testPosition] = testPiece
        }
        
        return TestBoard(TestSize(8, 8), testPieces)
    }

    override fun undo(): TestMoveResult {
        return try {
            val result = engine.undo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    override fun redo(): TestMoveResult {
        return try {
            val result = engine.redo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    override fun withBoard(board: TestBoard): TestGameRunner {
        println("DEBUG: withBoard called for checkers with ${board.size.rows}x${board.size.cols} board")
        println("DEBUG: Board pieces: ${board.pieces}")
        
        // TODO: Implement custom board setup for checkers
        // For now, return a fresh instance
        return CheckersTestGameRunner(board)
    }
}
