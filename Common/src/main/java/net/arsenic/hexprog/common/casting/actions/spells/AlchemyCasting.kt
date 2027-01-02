package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapEntityNotFound
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.circle.MishapNoSpellCircle
import at.petrak.hexcasting.api.misc.MediaConstants
import net.arsenic.hexprog.api.casting.mishaps.MishapDetuned
import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.api.casting.mishaps.MishapNoAlchemyRecipe
import net.arsenic.hexprog.common.lib.recipe.HexprogRecipeTypes
import net.arsenic.hexprog.common.misc.AlchemyInput
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.AlchemyRecipe
import net.arsenic.hexprog.common.misc.Value
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3

object AlchemyCasting {
    fun itemList(args: List<Iota>, env: CastingEnvironment, idx: Int, argc: Int): List<ItemEntity> =
        args.getList(idx, argc).map { iota ->
            val entity = (iota as? EntityIota)?.let {
                it.getEntity(env.world) ?: throw MishapEntityNotFound.of(it)
            }
            entity as? ItemEntity
                ?: throw MishapInvalidIota.ofType(args[idx], argc - (idx + 1), "hexprog.item_list")
        }

    fun toValue(iota: Iota): Value? = when (iota) {
        is DoubleIota -> Value.Num(iota.double)
        is Vec3Iota -> value(iota.vec3)
        else -> null
    }

    fun candidates(
        env: CastingEnvironment,
        process: AlchemyProcess,
        targets: List<ItemEntity>,
        catalyst: ItemEntity? = null,
    ): List<AlchemyRecipe> {
        val input = input(env, targets, catalyst)
        return env.world.recipeManager
            .getAllRecipesFor(HexprogRecipeTypes.byProcess(process))
            .sortedBy { it.id() }
            .map { it.value() }
            .filter { it.assign(input) != null }
            .sortedByDescending { it.specificity }
    }

    private fun tuned(
        env: CastingEnvironment,
        recipe: AlchemyRecipe,
        targets: List<ItemEntity>,
        answer: Value,
        catalyst: ItemEntity?,
    ): Boolean {
        val equation = recipe.tuning.orElse(null) ?: return false
        val slots = recipe.assign(input(env, targets, catalyst)) ?: return false

        val vars = mutableMapOf<String, Value>()
        var sum = Vec3.ZERO
        slots.forEachIndexed { i, slot ->
            val target = targets[slot]
            vars["in${i + 1}"] = value(target.position())
            vars["n${i + 1}"] = Value.Num(target.item.count.toDouble())
            sum = sum.add(target.position())
        }
        vars["center"] = value(sum.scale(1.0 / slots.size))
        if (catalyst != null) vars["catalyst"] = value(catalyst.position())
        if ("impetus" in equation.variables) {
            val circle = env as? CircleCastEnv ?: throw MishapNoSpellCircle()
            val impetus = circle.impetus ?: throw MishapNoSpellCircle()
            vars["impetus"] = value(Vec3.atCenterOf(impetus.blockPos))
        }

        return try {
            equation.accepts(answer, vars, recipe.tolerance)
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun select(
        env: CastingEnvironment,
        recipes: List<AlchemyRecipe>,
        targets: List<ItemEntity>,
        answer: Value?,
        catalyst: ItemEntity? = null,
    ): AlchemyRecipe =
        if (answer == null) {
            recipes.firstOrNull { it.tuning.isEmpty } ?: throw MishapDetuned()
        } else {
            val matches = recipes.filter { tuned(env, it, targets, answer, catalyst) }
            if (matches.isEmpty()) throw MishapDetuned()
            if (matches.size > 1) {
                Hexprog.LOGGER.warn(
                    "Ambiguous alchemy tuning match ({} recipes matched value {}); selecting first by specificity/id",
                    matches.size,
                    answer,
                )
            }
            matches.first()
        }

    fun craft(
        env: CastingEnvironment,
        process: AlchemyProcess,
        targets: List<ItemEntity>,
        answer: Value?,
    ): SpellAction.Result {
        val unique = targets.distinct()
        unique.forEach { env.assertEntityInRange(it) }

        val recipes = candidates(env, process, unique)
        if (recipes.isEmpty()) throw MishapNoAlchemyRecipe()

        return result(select(env, recipes, unique, answer), unique)
    }

    fun result(
        recipe: AlchemyRecipe,
        targets: List<ItemEntity>,
        catalyst: ItemEntity? = null,
    ) = SpellAction.Result(
        Spell(recipe, targets, catalyst),
        MediaConstants.DUST_UNIT * recipe.dust,
        targets.map { ParticleSpray.cloud(it.position().add(0.0, 0.25, 0.0), 1.0) },
    )

    private fun value(v: Vec3) = Value.Vector(v.x, v.y, v.z)

    private fun input(env: CastingEnvironment, targets: List<ItemEntity>, catalyst: ItemEntity?) =
        AlchemyInput(targets.map { it.item }, env.world.gameTime, catalyst?.item ?: ItemStack.EMPTY)

    private data class Spell(
        val recipe: AlchemyRecipe,
        val targets: List<ItemEntity>,
        val catalyst: ItemEntity?,
    ) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (targets.any { it.isRemoved } || catalyst?.isRemoved == true) return
            val slots = recipe.assign(input(env, targets, catalyst)) ?: return
            val at = targets.first().position()

            targets.forEachIndexed { i, target ->
                val stack = target.item.copy()
                stack.shrink(slots.count { it == i })
                if (stack.isEmpty) target.discard() else target.item = stack
            }

            for (result in recipe.results) {
                env.world.addFreshEntity(ItemEntity(env.world, at.x, at.y, at.z, result.copy()))
            }
        }
    }
}
