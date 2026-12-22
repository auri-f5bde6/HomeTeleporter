package com.github.auri_f5bde6.home_teleporter

import eu.pb4.polymer.core.api.other.PolymerComponent
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.BuiltInRegistries

object HomeTeleporterComponents {

    @JvmField
    val TELEPORTER_COMPONENTS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        HomeTeleporter.id("teleporter"),
        DataComponentType.builder<TeleporterDataComponent>().persistent(TeleporterDataComponent.CODEC).networkSynchronized(
            TeleporterDataComponent.STREAM_CODEC).build()
    )


    fun initialize(){
        PolymerComponent.registerDataComponent(TELEPORTER_COMPONENTS)
    }
}