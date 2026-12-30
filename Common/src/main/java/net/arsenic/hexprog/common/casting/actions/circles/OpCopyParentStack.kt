package net.arsenic.hexprog.common.casting.actions.circles

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import net.arsenic.hexprog.api.casting.circles.circleCallStack
import net.arsenic.hexprog.api.casting.mishaps.circle.MishapNoParentCircle

// Pushes a copy of the parent's stack
object OpCopyParentStack : Action {
    override fun operate(
        env: CastingEnvironment,
        image: CastingImage,
        continuation: SpellContinuation,
    ): OperationResult {
        val parent = image.circleCallStack.parent?.context ?: throw MishapNoParentCircle()
        val stack = TreeList.from(image.stack + parent.stack)
        return OperationResult(
            image.copy(stack = stack).withUsedOp(),
            listOf(),
            continuation,
            HexEvalSounds.NORMAL_EXECUTE.get(),
        )
    }
}
