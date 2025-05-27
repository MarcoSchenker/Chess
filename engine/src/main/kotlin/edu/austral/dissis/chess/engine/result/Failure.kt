package edu.austral.dissis.chess.engine.result

class Failure (val message : String): Result {
    fun getMessage(): String {
        return message
    }
}