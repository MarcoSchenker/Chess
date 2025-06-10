package edu.austral.dissis.chess.engine.exam

import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.chess.test.TestBoard
import edu.austral.dissis.chess.test.TestPiece
import edu.austral.dissis.chess.test.TestPosition
import edu.austral.dissis.chess.test.TestSize
import edu.austral.dissis.chess.test.game.*
import edu.austral.dissis.chess.ui.ClassicChessEngine

class DummyTestGameRunner : TestGameRunner {
    private val engine: ClassicChessEngine = ClassicChessEngine()
    
    override fun executeMove(from: TestPosition, to: TestPosition): TestMoveResult {
        try {
            // Crear el movimiento con las posiciones correctas
            val fromPos = Position(from.row, from.col)
            val toPos = Position(to.row, to.col)
            val move = Move(fromPos, toPos)
            
            // Aplicar el movimiento
            val result = engine.applyMove(move)
            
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
        // Obtener el estado actual del motor
        val currentState = engine.getBoard()
        
        val testPieces = mutableMapOf<TestPosition, TestPiece>()
        
        // Convertir las piezas del motor a piezas de test
        for (piece in currentState.pieces) {
            val testPosition = TestPosition(piece.position.column, piece.position.row)
            val pieceType = getPieceCode(piece)
            val pieceColor = if (piece.color == PlayerColor.WHITE) 'W' else 'B'
            val testPiece = TestPiece(pieceType, pieceColor)
            testPieces[testPosition] = testPiece
        }
        
        return TestBoard(TestSize(8, 8), testPieces)
    }
    override fun redo(): TestMoveResult {
        return try {
            val result = engine.redo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    override fun undo(): TestMoveResult {
        return try {
            val result = engine.undo()
            TestMoveSuccess(this)
        } catch (e: Exception) {
            TestMoveFailure(getBoard())
        }
    }

    private fun getPieceCode(piece : ChessPiece): Char {
        return when(piece.pieceId){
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
        // TODO: Implementar configuración de tablero personalizado
        // Por ahora, retornar una instancia nueva
        return DummyTestGameRunner()
    }
}
