package net.arsenic.hexprog.api.casting.circles

data class CircleFrame<S, D, C>(val site: S, val calledFrom: D, val context: C)

enum class CircleRoute {
    CALL,
    RETURN,
    CROSSED,
}

data class CircleCallStack<S, D, C>(val frames: List<CircleFrame<S, D, C>> = emptyList()) {
    val depth: Int get() = frames.size

    val parent: CircleFrame<S, D, C>? get() = frames.lastOrNull()

    fun route(site: S, enteredFrom: D): CircleRoute {
        val top = parent
        if (top != null && top.site == site && top.calledFrom != enteredFrom) return CircleRoute.RETURN

        val latest = frames.lastOrNull { it.site == site }
        return if (latest != null && latest.calledFrom != enteredFrom) CircleRoute.CROSSED
        else CircleRoute.CALL
    }

    fun push(site: S, calledFrom: D, context: C) =
        CircleCallStack(frames + CircleFrame(site, calledFrom, context))

    fun pop() = CircleCallStack(frames.dropLast(1))
}
