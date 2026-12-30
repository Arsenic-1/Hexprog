package net.arsenic.hexprog.api.mod

import me.fzzyhmstrs.fzzy_config.config.Config
import net.arsenic.hexprog.Hexprog

// guide: https://moddedmc.wiki/en/project/fzzy-config/latest/docs/config-design/New-Configs#2-config-creation
class HexprogCommonConfig : Config(Hexprog.id("common_config")) {

    var testValue = 1.5

    var maxCircleNestingDepth = 16
}
