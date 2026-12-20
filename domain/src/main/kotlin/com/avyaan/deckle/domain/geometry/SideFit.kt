package com.avyaan.deckle.domain.geometry

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot

/**
 * Puts a four-corner approximation back on an outline's straight sides. A polygon fit can only use points that
 * are on the outline, so on rounded corners (phone, ID card, pocket book) it cuts across them and tilts every
 * side. Here each side is taken from the longest straight run of the hull that goes its way, and the corners
 * are where those lines cross, which can be outside the outline.
 *
 * Works in pixels, not normalised points: angles need both axes on one scale.
 */
public object SideFit {
    private val SAME_WAY = cos(Math.toRadians(20.0)).toFloat()

    /** [hull] in order around the outline; [rough] its four corners. Null when the sides don't cross properly. */
    public fun refine(hull: List<PointN>, rough: List<PointN>): List<PointN>? {
        require(rough.size == 4)
        val sides = List(4) { rough[it] to rough[(it + 1) % 4] }
        val lines = sides.toMutableList()
        val longest = FloatArray(4)
        for (k in hull.indices) {
            val a = hull[k]
            val b = hull[(k + 1) % hull.size]
            val run = b - a
            val length = hypot(run.x, run.y)
            if (length == 0f) continue
            val middle = PointN((a.x + b.x) / 2f, (a.y + b.y) / 2f)
            val i = (0..3).minBy { distance(middle, sides[it]) }
            val side = sides[i].second - sides[i].first
            val alignment = abs(run.x * side.x + run.y * side.y) / (length * hypot(side.x, side.y))
            if (alignment > SAME_WAY && length > longest[i]) {
                longest[i] = length
                lines[i] = a to b
            }
        }
        return List(4) { crossing(lines[(it + 3) % 4], lines[it]) ?: return null }
    }

    private fun distance(p: PointN, segment: Pair<PointN, PointN>): Float {
        val u = segment.second - segment.first
        val v = p - segment.first
        val lengthSquared = u.x * u.x + u.y * u.y
        val t = if (lengthSquared == 0f) 0f else ((v.x * u.x + v.y * u.y) / lengthSquared).coerceIn(0f, 1f)
        return hypot(v.x - t * u.x, v.y - t * u.y)
    }

    private fun crossing(first: Pair<PointN, PointN>, second: Pair<PointN, PointN>): PointN? {
        val d = first.second - first.first
        val e = second.second - second.first
        val denominator = d.x * e.y - d.y * e.x
        if (abs(denominator) < 1e-3f) return null
        val gap = second.first - first.first
        val t = (gap.x * e.y - gap.y * e.x) / denominator
        return PointN(first.first.x + t * d.x, first.first.y + t * d.y)
    }
}
