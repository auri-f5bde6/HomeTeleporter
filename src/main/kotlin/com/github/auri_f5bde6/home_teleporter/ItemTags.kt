package com.github.auri_f5bde6.home_teleporter

import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item

object ItemTags {
    @JvmField
    val TELEPORTER = bind("teleporter")

    private fun bind(name: String): TagKey<Item> {
        return TagKey.create(Registries.ITEM, HomeTeleporter.id(name))
    }
}