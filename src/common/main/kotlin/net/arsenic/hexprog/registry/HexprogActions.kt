package net.arsenic.hexprog.registry

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.lib.HexRegistries
import at.petrak.hexcasting.common.lib.hex.HexActions
import net.arsenic.hexprog.casting.actions.spells.OpInfuse
import net.arsenic.hexprog.casting.actions.spells.OpNumberPattern
import net.arsenic.hexprog.casting.actions.spells.OpPrintSignature

object HexprogActions : HexprogRegistrar<ActionRegistryEntry>(
    HexRegistries.ACTION,
    { HexActions.REGISTRY },
) {
    val INFUSE = make("infuse", HexDir.WEST, "eed", OpInfuse)
    val NUMBER_STACK = make("number_to_stack", HexDir.EAST, "aaqa", OpNumberPattern)

    // THIS IS DEBUG I WILL KILL YOU IF THIS MAKES IT INTO RELEASE
    val SIGNATURE_PRINT = make("print_signature", HexDir.WEST, "qqqa", OpPrintSignature)

    val GREAT_CONGRATULATE = make("congratulate/great", HexDir.EAST, "qwwqqqwwqwded", OpInfuse)

    private fun make(name: String, startDir: HexDir, signature: String, action: Action) =
        make(name, startDir, signature) { action }

    private fun make(name: String, startDir: HexDir, signature: String, getAction: () -> Action) = register(name) {
        ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), getAction())
    }
}
