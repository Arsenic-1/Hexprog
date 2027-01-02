package net.arsenic.hexprog.common.casting.actions.math

import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern

object OpNumberPattern : ConstMediaAction {
    override val argc = 1
    private const val MAX_ABS_VALUE = 10_000L

    private val DQ = intArrayOf(1, 0, -1, -1, 0, 1)
    private val DR = intArrayOf(0, 1, 1, 0, -1, -1)

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val number = args.getInt(0, argc)
        return listOf(PatternIota(build(number)))
    }

    private fun turnDelta(c: Char): Int = when (c) {
        'w' -> 0
        'e' -> 1
        'd' -> 2
        's' -> 3
        'a' -> 4
        'q' -> 5
        else -> error("Unexpected angle char: $c")
    }

    private fun packEdge(q1: Int, r1: Int, q2: Int, r2: Int): String =
        if (q1 < q2 || (q1 == q2 && r1 < r2)) "$q1,$r1:$q2,$r2" else "$q2,$r2:$q1,$r1"

    private data class PathState(
        val value: Long,
        val sig: String,
        val q: Int,
        val r: Int,
        val dir: Int,
        val edges: Set<String>,
    )

    private fun initialState(prefix: String): PathState {
        var q = 0
        var r = 0
        var dir = 0
        val edges = mutableSetOf<String>()
        var nq = DQ[dir]
        var nr = DR[dir]
        edges.add(packEdge(q, r, nq, nr))
        q = nq
        r = nr
        for (c in prefix) {
            dir = (dir + turnDelta(c)) % 6
            nq = q + DQ[dir]
            nr = r + DR[dir]
            edges.add(packEdge(q, r, nq, nr))
            q = nq
            r = nr
        }
        return PathState(0L, prefix, q, r, dir, edges)
    }

    private fun build(number: Int): HexPattern {
        val goal = kotlin.math.abs(number.toLong())
        require(goal <= MAX_ABS_VALUE) { "Number magnitude $goal exceeds maximum supported value $MAX_ABS_VALUE" }

        val hexDir = if (number < 0) HexDir.NORTH_EAST else HexDir.SOUTH_EAST
        val prefix = if (number < 0) "dedd" else "aqaa"

        val queue = ArrayDeque(listOf(initialState(prefix)))
        val visits = HashMap<Long, Int>()

        while (queue.isNotEmpty()) {
            val state = queue.removeFirst()
            if (state.value == goal) return HexPattern.fromAngleString(state.sig, hexDir)

            val steps = listOf(
                'w' to state.value + 1L,
                'q' to state.value + 5L,
                'e' to state.value + 10L,
                'a' to state.value * 2L,
            )
            for ((turn, next) in steps) {
                if (next !in (state.value + 1L)..goal) continue
                if (visits.getOrDefault(next, 0) >= 4) continue
                val nextDir = (state.dir + turnDelta(turn)) % 6
                val nq = state.q + DQ[nextDir]
                val nr = state.r + DR[nextDir]
                val edge = packEdge(state.q, state.r, nq, nr)
                if (edge in state.edges) continue

                visits[next] = visits.getOrDefault(next, 0) + 1
                queue.add(PathState(next, state.sig + turn, nq, nr, nextDir, state.edges + edge))
            }
        }
        error("No pattern found for $number")
    }
}
