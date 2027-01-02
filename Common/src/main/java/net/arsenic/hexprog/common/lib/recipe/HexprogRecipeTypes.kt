package net.arsenic.hexprog.common.lib.recipe

import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.common.lib.HexprogRegistrar
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.AlchemyRecipe
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.RecipeType

object HexprogRecipeTypes : HexprogRegistrar<RecipeType<*>>(
    Registries.RECIPE_TYPE, { BuiltInRegistries.RECIPE_TYPE },
) {
    val INFUSE = register("infuse") { type("infuse") }
    val TRANSMUTE = register("transmute") { type("transmute") }
    val DISTILLATION = register("distillation") { type("distillation") }
    val SYNTHESIS = register("synthesis") { type("synthesis") }

    fun byProcess(process: AlchemyProcess): RecipeType<AlchemyRecipe> = when (process) {
        AlchemyProcess.INFUSE -> INFUSE.value
        AlchemyProcess.TRANSMUTE -> TRANSMUTE.value
        AlchemyProcess.DISTILLATION -> DISTILLATION.value
        AlchemyProcess.SYNTHESIS -> SYNTHESIS.value
    }

    private fun type(name: String): RecipeType<AlchemyRecipe> = object : RecipeType<AlchemyRecipe> {
        override fun toString() = Hexprog.id(name).toString()
    }
}
