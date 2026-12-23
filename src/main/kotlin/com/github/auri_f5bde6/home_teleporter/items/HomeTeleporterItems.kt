package com.github.auri_f5bde6.home_teleporter

import com.github.auri_f5bde6.home_teleporter.items.TeleporterItem
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item


object HomeTeleporterItems {
    @JvmField
    val TELEPORTER = registerItem("teleporter", ::TeleporterItem, Item.Properties().stacksTo(1).durability(20))

    private fun registerItem(
        name: String,
        itemFactory: (Item.Properties) -> Item,
        properties: Item.Properties
    ): Item {
        return registerItem(ResourceKey.create(Registries.ITEM, HomeTeleporter.id(name)), itemFactory, properties)
    }

    private fun registerItem(
        key: ResourceKey<Item>,
        itemFactory: (Item.Properties) -> Item,
        properties: Item.Properties
    ): Item {
        val item = itemFactory(properties.setId(key))
        if (item is BlockItem) {
            item.registerBlocks(Item.BY_BLOCK, item)
        }

        return Registry.register(BuiltInRegistries.ITEM, key, item)
    }

    fun initialize() {}
}