package edu.austral.dissis.common.result

interface Result {
    fun isSuccess(): Boolean{
        return this is Valid
    }
}