package net.arsenic.hexprog.common.lib

import net.arsenic.hexprog.common.misc.AlchemicalProperties
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries

object HexprogDataComponents : HexprogRegistrar<DataComponentType<*>>(
    Registries.DATA_COMPONENT_TYPE,
    { BuiltInRegistries.DATA_COMPONENT_TYPE },
) {
    val ALCHEMICAL_PROPERTIES = register("alchemical_properties") {
        DataComponentType.builder<AlchemicalProperties>()
            .persistent(AlchemicalProperties.CODEC)
            .networkSynchronized(AlchemicalProperties.STREAM_CODEC)
            .build()
    }
}
