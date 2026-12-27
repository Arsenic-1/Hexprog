package net.arsenic.hexprog.config

import net.arsenic.hexprog.Hexprog
import me.fzzyhmstrs.fzzy_config.config.Config

// guide: https://moddedmc.wiki/en/project/fzzy-config/latest/docs/config-design/New-Configs#2-config-creation
class HexprogClientConfig : Config(Hexprog.id("client_config")) {

    var testValue = 2.0

}