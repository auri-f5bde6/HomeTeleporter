package com.github.auri_f5bde6.home_teleporter

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class TranslationKey(val key: String) {

    private fun extend(key: String): TranslationKey {
        return TranslationKey("${this.key}.${key}")
    }
    fun get(): MutableComponent{
        return Component.translatable(key)
    }
    fun get(vararg args: Any): MutableComponent{
        return Component.translatable(key, *args)
    }

    companion object{
        private val BASE = TranslationKey(HomeTeleporter.MOD_ID)

        private val TELEPORTER = BASE.extend("teleporter")

        private val OVERLAY = TELEPORTER.extend("overlay")
        val SETTING_COOLDOWN = OVERLAY.extend("setting_cooldown")
        val POSITION_UNSET = OVERLAY.extend("position_unset")

        private val COUNTDOWN = OVERLAY.extend("countdown")
        val SETTING_COUNTDOWN = COUNTDOWN.extend("setting")
        val TELEPORT_COUNTDOWN = SETTING_COUNTDOWN.extend("teleport")

        val MODE = TELEPORTER.extend("mode")
        val TELEPORT_MODE = MODE.extend("teleport")
        val SETTING_MODE = MODE.extend("setting")

        private val TOOLTIP = TELEPORTER.extend("tooltip")
        val HOWTO_TOOLTIP = TOOLTIP.extend("shift_use")
        val TELEPORT_TOOLTIP = TOOLTIP.extend("teleport")
        val SETTING_TOOLTIP = TOOLTIP.extend("setting")

        fun from(mode: TeleporterData.Mode): TranslationKey{
            return when(mode){
                TeleporterData.Mode.Teleport -> TELEPORT_MODE
                TeleporterData.Mode.Setting -> SETTING_MODE
            }
        }
    }
}