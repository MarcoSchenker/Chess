package edu.austral.dissis.chess.checkers

import edu.austral.dissis.chess.ui.ClassicCheckersEngine
import edu.austral.dissis.chess.gui.*

fun main() {
    println("🔴⚫ Starting Checkers Game! ⚫🔴")
    
    val checkersEngine = ClassicCheckersEngine()
    
    // Initialize the game
    val initialState = checkersEngine.init()
    println("Initial board created with ${initialState.pieces.size} pieces")
    println("Board size: ${initialState.boardSize.rows}x${initialState.boardSize.columns}")
    println("Current player: ${initialState.currentPlayer}")
    
    // Print initial board
    printBoard(initialState.pieces)
    
    // Try a simple move: move a black piece forward
    println("\n🎯 Attempting to move black piece from (1,2) to (2,3)...")
    val move1 = Move(Position(2, 1), Position(3, 2))
    val result1 = checkersEngine.applyMove(move1)
    
    when (result1) {
        is NewGameState -> {
            println("✅ Move successful!")
            println("Current player: ${result1.currentPlayer}")
            printBoard(result1.pieces)
        }
        is InvalidMove -> {
            println("❌ Invalid move: ${result1.reason}")
        }
        is GameOver -> {
            println("🏁 Game over! Winner: ${result1.winner}")
        }
        else -> {
            println("🤔 Unexpected result: $result1")
        }
    }
    
    // Try another move: move white piece forward
    println("\n🎯 Attempting to move white piece from (6,1) to (5,2)...")
    val move2 = Move(Position(6, 1), Position(5, 2))
    val result2 = checkersEngine.applyMove(move2)
    
    when (result2) {
        is NewGameState -> {
            println("✅ Move successful!")
            println("Current player: ${result2.currentPlayer}")
            printBoard(result2.pieces)
        }
        is InvalidMove -> {
            println("❌ Invalid move: ${result2.reason}")
        }
        is GameOver -> {
            println("🏁 Game over! Winner: ${result2.winner}")
        }
        else -> {
            println("🤔 Unexpected result: $result2")
        }
    }
    
    println("\n🎮 Checkers demo completed!")
}

fun printBoard(pieces: List<ChessPiece>) {
    println("\n  1 2 3 4 5 6 7 8")
    for (row in 1..8) {
        print("$row ")
        for (col in 1..8) {
            val piece = pieces.find { it.position.row == row && it.position.column == col }
            when {
                piece != null -> {
                    val symbol = when {
                        piece.pieceId.contains("man") && piece.color == PlayerColor.WHITE -> "♙"
                        piece.pieceId.contains("man") && piece.color == PlayerColor.BLACK -> "♟"
                        piece.pieceId.contains("king") && piece.color == PlayerColor.WHITE -> "♔"
                        piece.pieceId.contains("king") && piece.color == PlayerColor.BLACK -> "♚"
                        else -> "?"
                    }
                    print("$symbol ")
                }
                (row + col) % 2 == 1 -> print("▢ ") // Dark square
                else -> print("  ") // Light square (not used in checkers)
            }
        }
        println()
    }
}
