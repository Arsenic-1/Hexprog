package net.arsenic.hexprog.common.casting.actions.circles

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.circles.ICircleComponent
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.mod.HexConfig
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import net.arsenic.hexprog.api.casting.circles.circleCallStack
import net.arsenic.hexprog.api.casting.mishaps.circle.MishapNoParentCircle
import net.arsenic.hexprog.common.blocks.circles.directrix.BlockNitwitDirectrix
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3

// Get pos (directrix), facing direction (directrix), lower and upper corner of a sub circle
class OpSubCircleQuery(private val query: Query) : Action {
    enum class Query { POSITION, FACING, LOWER_NORTH_WEST, UPPER_SOUTH_EAST }

    override fun operate(
        env: CastingEnvironment,
        image: CastingImage,
        continuation: SpellContinuation,
    ): OperationResult {
        val door = image.circleCallStack.parent?.site ?: throw MishapNoParentCircle()
        val facing = env.world.getBlockState(door)
            .getOptionalValue(BlockNitwitDirectrix.FACING)
            .orElseThrow { MishapNoParentCircle() }

        val result: Vec3 = when (query) {
            Query.POSITION -> Vec3.atCenterOf(door)
            Query.FACING -> Vec3.atLowerCornerOf(facing.normal)
            Query.LOWER_NORTH_WEST -> corner(env.world, door, facing, ::minOf)
            Query.UPPER_SOUTH_EAST -> corner(env.world, door, facing, ::maxOf)
        }

        return OperationResult(
            image.copy(stack = image.stack.appended(Vec3Iota(result))).withUsedOp(),
            listOf(),
            continuation,
            HexEvalSounds.NORMAL_EXECUTE.get(),
        )
    }

    private fun corner(world: ServerLevel, door: BlockPos, facing: Direction, pick: (Int, Int) -> Int): Vec3 {
        val limit = HexConfig.server().maxSpellCircleLength()
        val found = linkedSetOf(door)
        val todo = mutableListOf(door.relative(facing) to facing)

        while (todo.isNotEmpty() && found.size < limit) {
            val (pos, enteredFrom) = todo.removeAt(todo.lastIndex)
            if (pos in found) continue
            val state = world.getBlockState(pos)
            val component = state.block as? ICircleComponent ?: continue
            if (!component.canEnterFromDirection(enteredFrom, pos, state, world)) continue
            found.add(pos)
            if (state.block is BlockNitwitDirectrix) continue
            component.possibleExitDirections(pos, state, world).forEach { dir ->
                todo.add(pos.relative(dir) to dir)
            }
        }

        return Vec3.atCenterOf(
            found.reduce { a, b -> BlockPos(pick(a.x, b.x), pick(a.y, b.y), pick(a.z, b.z)) },
        )
    }
}
