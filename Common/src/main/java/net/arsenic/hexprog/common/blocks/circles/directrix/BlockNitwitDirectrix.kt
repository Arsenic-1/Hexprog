package net.arsenic.hexprog.common.blocks.circles.directrix

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent
import at.petrak.hexcasting.api.casting.circles.ICircleComponent
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import net.arsenic.hexprog.api.casting.circles.CircleRouter
import net.arsenic.hexprog.api.casting.circles.RouteResult
import net.arsenic.hexprog.api.casting.mishaps.circle.MishapCircleNesting
import net.arsenic.hexprog.api.mod.HexprogConfigs
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DirectionProperty
import java.util.EnumSet

class BlockNitwitDirectrix(properties: BlockBehaviour.Properties) : BlockCircleComponent(properties) {
    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(ENERGIZED, false)
                .setValue(FACING, Direction.NORTH),
        )
    }

    override fun acceptControlFlow(
        imageIn: CastingImage,
        env: CircleCastEnv,
        enterDir: Direction,
        pos: BlockPos,
        bs: BlockState,
        world: ServerLevel,
    ): ICircleComponent.ControlFlow {
        val maxDepth = HexprogConfigs.COMMON_CONFIG.maxCircleNestingDepth

        return when (val result = CircleRouter.route(imageIn, pos, enterDir, maxDepth)) {
            is RouteResult.Proceed -> {
                val facing = bs.getValue(FACING)
                val exit = if (result.intoChild) facing else facing.opposite
                ICircleComponent.ControlFlow.Continue(result.image, listOf(exitPositionFromDirection(pos, exit)))
            }

            is RouteResult.Fail -> {
                val mishap = MishapCircleNesting(result.reason, pos)
                fakeThrowMishap(pos, bs, imageIn, env, mishap)
                mishap.errorMessageWithName(env, Mishap.Context(null, bs.block.name))
                    ?.let { env.impetus?.postMishap(it) }
                ICircleComponent.ControlFlow.Stop()
            }
        }
    }

    override fun canEnterFromDirection(
        enterDir: Direction,
        pos: BlockPos,
        bs: BlockState,
        world: ServerLevel,
    ): Boolean = enterDir.axis != bs.getValue(FACING).axis

    override fun possibleExitDirections(pos: BlockPos, bs: BlockState, world: Level): EnumSet<Direction> =
        EnumSet.of(bs.getValue(FACING), bs.getValue(FACING).opposite)

    override fun normalDir(pos: BlockPos, bs: BlockState, world: Level, recursionLeft: Int): Direction =
        normalDirOfOther(pos.relative(bs.getValue(FACING)), world, recursionLeft)

    override fun particleHeight(pos: BlockPos, bs: BlockState, world: Level): Float = 0.5f

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        placeStateDirAndSneak(defaultBlockState(), context)

    override fun rotate(state: BlockState, rotation: Rotation): BlockState =
        state.setValue(FACING, rotation.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    companion object {
        val FACING: DirectionProperty = BlockStateProperties.FACING
    }
}
