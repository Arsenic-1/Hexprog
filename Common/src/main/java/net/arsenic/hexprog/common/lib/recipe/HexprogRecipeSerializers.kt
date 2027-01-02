package net.arsenic.hexprog.common.lib.recipe

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.arsenic.hexprog.common.lib.HexprogRegistrar
import net.arsenic.hexprog.common.misc.AlchemicalProperty
import net.arsenic.hexprog.common.misc.AlchemyIngredient
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.AlchemyRecipe
import net.arsenic.hexprog.common.misc.Equation
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import java.math.BigDecimal


object HexprogRecipeSerializers : HexprogRegistrar<RecipeSerializer<*>>(
    Registries.RECIPE_SERIALIZER, { BuiltInRegistries.RECIPE_SERIALIZER },
) {
    val INFUSE = register("infuse") { serializer(AlchemyProcess.INFUSE) }
    val TRANSMUTE = register("transmute") { serializer(AlchemyProcess.TRANSMUTE) }
    val DISTILLATION = register("distillation") { serializer(AlchemyProcess.DISTILLATION) }
    val SYNTHESIS = register("synthesis") { serializer(AlchemyProcess.SYNTHESIS) }

    fun byProcess(process: AlchemyProcess): RecipeSerializer<AlchemyRecipe> = when (process) {
        AlchemyProcess.INFUSE -> INFUSE.value
        AlchemyProcess.TRANSMUTE -> TRANSMUTE.value
        AlchemyProcess.DISTILLATION -> DISTILLATION.value
        AlchemyProcess.SYNTHESIS -> SYNTHESIS.value
    }

    private val INGREDIENT: Codec<AlchemyIngredient> = RecordCodecBuilder.create<AlchemyIngredient> { instance ->
        instance.group(
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("ingredient").forGetter { it.ingredient },
            AlchemicalProperty.CODEC.listOf().optionalFieldOf("properties", emptyList())
                .forGetter { it.properties },
        ).apply(instance, ::AlchemyIngredient)
    }.validate {
        if (it.ingredient.isEmpty && it.properties.isEmpty()) {
            DataResult.error { "An ingredient needs an item or a property" }
        } else {
            DataResult.success(it)
        }
    }

    private val TUNING: Codec<Equation> = Codec.either(Codec.DOUBLE, Codec.STRING).comapFlatMap(
        { either ->
            val source = either.map({ BigDecimal.valueOf(it).toPlainString() }, { it })
            try {
                DataResult.success(Equation.parse(source))
            } catch (e: IllegalArgumentException) {
                DataResult.error { "Bad tuning \"$source\": ${e.message}" }
            }
        },
        { Either.right(it.source) },
    )

    private fun variables(process: AlchemyProcess, ingredients: Int): Set<String> = buildSet {
        for (i in 1..maxOf(ingredients, 1)) {
            add("in$i")
            add("n$i")
        }
        add("center")
        add("impetus")
        if (process == AlchemyProcess.TRANSMUTE) add("catalyst")
    }

    private fun recipeCodec(process: AlchemyProcess): MapCodec<AlchemyRecipe> =
        RecordCodecBuilder.mapCodec<AlchemyRecipe> { instance ->
            instance.group(
                INGREDIENT.listOf(0, AlchemyRecipe.MAX_INGREDIENTS).optionalFieldOf("ingredients", emptyList())
                    .forGetter { it.inputs },
                ItemStack.STRICT_CODEC.listOf(0, 16).optionalFieldOf("results", emptyList())
                    .forGetter { it.results },
                Codec.intRange(0, 100_000).optionalFieldOf("dust", 1).forGetter { it.dust },
                INGREDIENT.optionalFieldOf("catalyst").forGetter { it.catalyst },
                AlchemicalProperty.CODEC.optionalFieldOf("property").forGetter { it.property },
                TUNING.optionalFieldOf("tuning").forGetter { it.tuning },
                Codec.doubleRange(0.0, 1000.0).optionalFieldOf("tolerance", 0.1).forGetter { it.tolerance },
            ).apply(instance) { inputs, results, dust, catalyst, property, tuning, tolerance ->
                AlchemyRecipe(process, inputs, results, dust, catalyst, property, tuning, tolerance)
            }
        }.validate { recipe ->
            val problem = problem(process, recipe)
            if (problem == null) DataResult.success(recipe) else DataResult.error { problem }
        }

    private fun problem(process: AlchemyProcess, recipe: AlchemyRecipe): String? {
        val unknown = recipe.tuning.map { it.variables - variables(process, recipe.inputs.size) }
            .orElse(emptySet())
        if (unknown!!.isNotEmpty()) return "Unknown names in tuning: $unknown"

        if (process == AlchemyProcess.TRANSMUTE) {
            return when {
                recipe.catalyst.isEmpty -> "Transmute recipes need a \"catalyst\""
                recipe.inputs.size > 1 -> "Transmute recipes take at most one ingredient"
                recipe.property.isPresent == recipe.results.isNotEmpty() ->
                    "Transmute recipes need either a \"property\" or \"results\""
                else -> null
            }
        }

        return when {
            recipe.catalyst.isPresent || recipe.property.isPresent ->
                "\"catalyst\" and \"property\" are only for transmute recipes"
            recipe.inputs.isEmpty() -> "${process.serializedName} recipes need ingredients"
            recipe.results.isEmpty() -> "${process.serializedName} recipes need results"
            process == AlchemyProcess.DISTILLATION && recipe.inputs.size != 1 ->
                "distillation recipes take exactly one ingredient"
            else -> null
        }
    }

    private fun serializer(process: AlchemyProcess): RecipeSerializer<AlchemyRecipe> = object : RecipeSerializer<AlchemyRecipe> {
        private val mapCodec = recipeCodec(process)
        private val packetCodec: StreamCodec<RegistryFriendlyByteBuf, AlchemyRecipe> =
            ByteBufCodecs.fromCodecWithRegistries(mapCodec.codec())

        override fun codec(): MapCodec<AlchemyRecipe> = mapCodec

        override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, AlchemyRecipe> = packetCodec
    }
}
