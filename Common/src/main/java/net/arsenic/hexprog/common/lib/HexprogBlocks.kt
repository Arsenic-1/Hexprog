package net.arsenic.hexprog.common.lib

import net.arsenic.hexprog.common.blocks.circles.directrix.BlockNitwitDirectrix
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockBehaviour

object HexprogBlocks : HexprogRegistrar<Block>(
    Registries.BLOCK,
    { BuiltInRegistries.BLOCK },
) {
    val NITWIT_DIRECTRIX = register("directrix/nitwit") {
        BlockNitwitDirectrix(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4f, 4f))
    }
}
