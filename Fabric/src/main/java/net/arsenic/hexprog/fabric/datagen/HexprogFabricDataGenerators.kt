package net.arsenic.hexprog.fabric.datagen

import net.arsenic.hexprog.datagen.tag.HexprogActionTagProvider
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator

object HexprogFabricDataGenerators : DataGeneratorEntrypoint {
    override fun onInitializeDataGenerator(gen: FabricDataGenerator) {
        val pack = gen.createPack()

        pack.addProvider(::HexprogActionTagProvider)
    }
}
