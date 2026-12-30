package net.arsenic.hexprog.api.casting.circles

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexImageComponents
import net.arsenic.hexprog.common.lib.hex.HexprogImageComponents
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction

val CastingImage.circleCallStack: HexCircleCallStack
    get() = getComponent(HexprogImageComponents.CALL_STACK.value) ?: CircleCallStack()

private fun CastingImage.withCircleCallStack(calls: HexCircleCallStack): CastingImage {
    val type = HexprogImageComponents.CALL_STACK.value
    return if (calls.depth == 0) withoutComponent(type) else withComponent(type, calls)
}

sealed interface RouteResult {
    data class Proceed(val image: CastingImage, val intoChild: Boolean) : RouteResult

    data class Fail(val reason: String) : RouteResult
}

object CircleRouter {
    fun route(image: CastingImage, site: BlockPos, enteredFrom: Direction, maxDepth: Int): RouteResult {
        val calls = image.circleCallStack
        return when (calls.route(site, enteredFrom)) {
            CircleRoute.CALL -> call(image, calls, site, enteredFrom, maxDepth)
            CircleRoute.RETURN -> finish(image, calls)
            CircleRoute.CROSSED -> RouteResult.Fail("crossed")
        }
    }

    private fun call(
        image: CastingImage,
        calls: HexCircleCallStack,
        site: BlockPos,
        enteredFrom: Direction,
        maxDepth: Int,
    ): RouteResult {
        if (calls.depth >= maxDepth) return RouteResult.Fail("too_deep")

        val suspended = image.withCircleCallStack(CircleCallStack())
        val deeper = calls.push(site, enteredFrom, suspended)
        if (isTooLarge(deeper.frames.map { it.context })) return RouteResult.Fail("too_large")

        return RouteResult.Proceed(CastingImage().withCircleCallStack(deeper), intoChild = true)
    }

    private fun finish(image: CastingImage, calls: HexCircleCallStack): RouteResult {
        val parent = calls.parent!!.context
        val remaining = calls.pop()
        val resumed = parent.copy(stack = TreeList.from(parent.stack + image.stack))
        if (isTooLarge(remaining.frames.map { it.context } + resumed)) return RouteResult.Fail("too_large")

        return RouteResult.Proceed(resumed.withCircleCallStack(remaining), intoChild = false)
    }

    private fun isTooLarge(images: List<CastingImage>): Boolean {
        val all = ArrayList<Iota>()
        for (image in images) {
            all.addAll(image.stack)
            for (entry in image.parenthesized) all.add(entry.iota)
            image.getComponent(HexImageComponents.RAVENMIND.get())?.let { all.add(it) }
        }
        return IotaType.isTooLargeToSerialize(all)
    }
}
