package com.example.ui.component

import com.example.model.Option
import com.example.model.Roulette
import org.junit.Assert.assertEquals
import org.junit.Test

class SpinWheelResultTest {

    @Test
    fun `piece count includes option quantity`() {
        val roulette = Roulette(
            name = "test",
            options = listOf(
                Option("A", 0xFF000000, quantity = 3),
                Option("B", 0xFF000000, quantity = 1),
            )
        )
        assertEquals(4, roulette.pieceCount())
    }

    @Test
    fun `no rotation lands on the last piece`() {
        // Pointer sits at 0 deg; the piece just before 360 deg is the last one drawn.
        assertEquals(3, resultIndexFor(0f, 4))
        assertEquals(3, resultIndexFor(720f, 4))
    }

    @Test
    fun `rotating clockwise moves earlier pieces under the pointer`() {
        // 4 pieces of 90 deg. Rotating 300 deg clockwise brings piece 0 (0..90) to 300..390.
        assertEquals(0, resultIndexFor(300f, 4))
        assertEquals(1, resultIndexFor(200f, 4))
        assertEquals(2, resultIndexFor(100f, 4))
    }

    @Test
    fun `result index is always inside the wheel`() {
        for (pieces in 1..30) {
            for (deg in 0 until 3600) {
                val index = resultIndexFor(deg.toFloat() + 0.5f, pieces)
                assert(index in 0 until pieces)
            }
        }
    }
}
