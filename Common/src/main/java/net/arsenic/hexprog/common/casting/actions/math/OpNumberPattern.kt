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

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val number = args.getInt(0, argc)
        return listOf(PatternIota(build(number)))
    }

    private fun build(number: Int): HexPattern {
        val dir = if (number < 0) HexDir.NORTH_EAST else HexDir.SOUTH_EAST
        val prefix = if (number < 0) "dedd" else "aqaa"
        val goal = kotlin.math.abs(number)

        val queue = ArrayDeque(listOf(0 to prefix))
        val visits = HashMap<Int, Int>()

        while (queue.isNotEmpty()) {
            val (value, sig) = queue.removeFirst()
            if (value == goal) return HexPattern.fromAngleString(sig, dir)

            val steps = listOf('w' to value + 1, 'q' to value + 5,
                               'e' to value + 10, 'a' to value * 2)
            for ((turn, next) in steps) {
                if (next !in (value + 1)..goal) continue
                if (visits.getOrDefault(next, 0) >= 4) continue
                try { HexPattern.fromAngleString(sig + turn, dir) }
                catch (e: IllegalStateException) { continue }
                visits[next] = visits.getOrDefault(next, 0) + 1
                queue.add(next to sig + turn)
            }
        }
        error("No pattern found for $number")
    }
}
