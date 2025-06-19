package edu.austral.dissis.chess

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class JavaKotlinMainTest {
    @Test
    fun `test getMessage`() {
        assertEquals("Hello      World!", edu.austral.dissis.chess.KotlinMain.getMessage())
    }
}
