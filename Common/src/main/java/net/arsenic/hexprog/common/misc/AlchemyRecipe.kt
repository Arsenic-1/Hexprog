package net.arsenic.hexprog.common.misc

import com.mojang.serialization.Codec
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.lib.recipe.HexprogRecipeSerializers
import net.arsenic.hexprog.common.lib.recipe.HexprogRecipeTypes
import net.minecraft.core.HolderLookup
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import java.util.Optional

enum class AlchemyProcess : StringRepresentable {
    INFUSE,
    TRANSMUTE,
    DISTILLATION,
    SYNTHESIS;

    override fun getSerializedName(): String = name.lowercase()

    companion object {
        val CODEC: Codec<AlchemyProcess> = StringRepresentable.fromEnum { entries.toTypedArray() }
    }
}

data class AlchemyIngredient(
    val ingredient: Optional<Ingredient>,
    val properties: List<AlchemicalProperty>,
) {
    fun test(stack: ItemStack, now: Long): Boolean {
        if (stack.isEmpty) return false
        if (ingredient.isPresent && !ingredient.get().test(stack)) return false

        val found = stack.get(HexprogDataComponents.ALCHEMICAL_PROPERTIES.value)?.active(now).orEmpty()
        return properties.all { wanted -> found.any { it.property == wanted } }
    }
}

data class AlchemyInput(
    val stacks: List<ItemStack>,
    val now: Long,
    val catalyst: ItemStack = ItemStack.EMPTY,
) : RecipeInput {
    override fun getItem(index: Int): ItemStack = stacks[index]

    override fun size(): Int = stacks.size
}

class AlchemyRecipe(
    val process: AlchemyProcess,
    val inputs: List<AlchemyIngredient>,
    val results: List<ItemStack>,
    val dust: Int,
    val catalyst: Optional<AlchemyIngredient>,
    val property: Optional<AlchemicalProperty>,
    val tuning: Optional<Equation>,
    val tolerance: Double,
) : Recipe<AlchemyInput> {
    fun assign(input: AlchemyInput): IntArray? {
        if (catalyst.isPresent) {
            if (!catalyst.get().test(input.catalyst, input.now)) return null
        } else if (!input.catalyst.isEmpty) return null

        if (inputs.isEmpty()) return if (input.stacks.size == 1 && !input.stacks[0].isEmpty) intArrayOf(0) else null

        if (input.stacks.isEmpty() || input.stacks.size > inputs.size) return null

        val used = IntArray(input.stacks.size)
        val slots = IntArray(inputs.size)

        fun fill(next: Int): Boolean {
            if (next == inputs.size) return used.all { it > 0 }
            for ((i, stack) in input.stacks.withIndex()) {
                if (used[i] >= stack.count || !inputs[next].test(stack, input.now)) continue
                used[i]++
                slots[next] = i
                if (fill(next + 1)) return true
                used[i]--
            }
            return false
        }

        return if (fill(0)) slots else null
    }

    val specificity: Int
        get() = inputs.sumOf {
            100 + (if (it.ingredient.isPresent) 10 else 0) + it.properties.size
        }

    override fun matches(input: AlchemyInput, level: Level): Boolean = assign(input) != null

    override fun assemble(input: AlchemyInput, registries: HolderLookup.Provider): ItemStack =
        getResultItem(registries).copy()

    override fun getResultItem(registries: HolderLookup.Provider): ItemStack =
        results.firstOrNull() ?: ItemStack.EMPTY

    override fun canCraftInDimensions(width: Int, height: Int): Boolean = true

    override fun isSpecial(): Boolean = true

    override fun getSerializer(): RecipeSerializer<*> = HexprogRecipeSerializers.byProcess(process)

    override fun getType(): RecipeType<*> = HexprogRecipeTypes.byProcess(process)

    companion object {
        const val MAX_INGREDIENTS = 6
    }
}
