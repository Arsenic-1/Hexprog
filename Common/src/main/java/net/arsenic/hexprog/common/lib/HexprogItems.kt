package net.arsenic.hexprog.common.lib

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item

object HexprogItems : HexprogRegistrar<Item>(
    Registries.ITEM,
    { BuiltInRegistries.ITEM },
) {
    val NITWIT_DIRECTRIX = register("directrix/nitwit") {
        BlockItem(HexprogBlocks.NITWIT_DIRECTRIX.value, Item.Properties())
    }
}
