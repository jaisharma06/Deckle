package com.avyaan.deckle.domain.geometry

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SideFitTest {
    /** A 100 × 200 rectangle with its corners rounded off, clockwise from the top edge. */
    private val rounded = listOf(
        PointN(20f, 0f), PointN(80f, 0f), PointN(94f, 6f), PointN(100f, 20f),
        PointN(100f, 180f), PointN(94f, 194f), PointN(80f, 200f), PointN(20f, 200f),
        PointN(6f, 194f), PointN(0f, 180f), PointN(0f, 20f), PointN(6f, 6f),
    )

    @Test
    fun `a fit that cuts the rounded corners is squared up`() {
        val tilted = listOf(PointN(20f, 0f), PointN(100f, 20f), PointN(80f, 200f), PointN(0f, 180f))

        val fitted = SideFit.refine(rounded, tilted)!!

        val expected = listOf(PointN(0f, 0f), PointN(100f, 0f), PointN(100f, 200f), PointN(0f, 200f))
        fitted.zip(expected).forEach { (got, want) ->
            assertThat(got.x).isWithin(0.01f).of(want.x)
            assertThat(got.y).isWithin(0.01f).of(want.y)
        }
    }

    @Test
    fun `sides that never cross give nothing`() {
        val flat = listOf(PointN(0f, 0f), PointN(10f, 0f), PointN(20f, 0f), PointN(30f, 0f))

        assertThat(SideFit.refine(flat, flat)).isNull()
    }
}
