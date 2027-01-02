package net.arsenic.hexprog.common.lib.hex

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.lib.HexRegistries
import at.petrak.hexcasting.common.lib.hex.HexActions
import net.arsenic.hexprog.common.casting.actions.circles.OpCopyParentStack
import net.arsenic.hexprog.common.casting.actions.circles.OpSubCircleQuery
import net.arsenic.hexprog.common.casting.actions.math.OpNumberPattern
import net.arsenic.hexprog.common.casting.actions.spells.OpApplyTransmutation
import net.arsenic.hexprog.common.casting.actions.spells.OpDistillation
import net.arsenic.hexprog.common.casting.actions.spells.OpInfuse
import net.arsenic.hexprog.common.casting.actions.spells.OpSynthesis
import net.arsenic.hexprog.common.lib.HexprogRegistrar

object HexprogActions : HexprogRegistrar<ActionRegistryEntry>(
    HexRegistries.ACTION,
    { HexActions.REGISTRY },
) {
    val NUMBER_STACK = make("number_to_stack", HexDir.EAST, "aaqa", OpNumberPattern)


    val INFUSE       = make("alchemical/infuse",       HexDir.WEST, "eed",                   OpInfuse            )
    val TRANSMUTE    = make("alchemical/transmute",    HexDir.EAST, "wqaqwqqaq",             OpApplyTransmutation)
    val DISTILLATION = make("alchemical/distillation", HexDir.WEST, "dwddaaddqqaa",          OpDistillation      )
    val SYNTHESIS    = make("alchemical/synthesis",    HexDir.WEST, "wawaaddadaddaawaweede", OpSynthesis         )

    val COPY_PARENT_STACK = make("circle/copy_parent_stack", HexDir.EAST, "qaqwqaqwq",  OpCopyParentStack)
    val SUB_CIRCLE_POS    = make("circle/sub_pos",           HexDir.EAST, "qaqwqaqwaa", OpSubCircleQuery(OpSubCircleQuery.Query.POSITION))
    val SUB_CIRCLE_DIR    = make("circle/sub_dir",           HexDir.EAST, "qaqwqaqwde", OpSubCircleQuery(OpSubCircleQuery.Query.FACING))
    val SUB_CIRCLE_MIN    = make("circle/sub_bounds/min",    HexDir.EAST, "qaqwqaqwwa", OpSubCircleQuery(OpSubCircleQuery.Query.LOWER_NORTH_WEST))
    val SUB_CIRCLE_MAX    = make("circle/sub_bounds/max",    HexDir.EAST, "qaqwqaqwee", OpSubCircleQuery(OpSubCircleQuery.Query.UPPER_SOUTH_EAST))


    private fun make(name: String, startDir: HexDir, signature: String, action: Action) = register(name) {
        ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action)
    }
}
