package com.github.auri_f5bde6.home_teleporter

import com.github.auri_f5bde6.home_teleporter.items.TeleporterItem
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.component.UseCooldown
import kotlin.math.floor
import kotlin.math.round


object HomeTeleporterItems {


    @JvmField
    val TELEPORTER = registerItem(
        "teleporter",
        { p -> TeleporterItem(p,  1 * 60 * 20, 1 * 60 * 20) },
        Item.Properties()
            .stacksTo(1)
            .durability(2)
            .component(DataComponents.USE_COOLDOWN, TeleporterItem.USE_COOLDOWN)
    )

    @JvmField
    val ENHANCED_TELEPORTER = registerItem(
        "enhanced_teleporter",
        { p -> TeleporterItem(p, floor(0.5f *60f * 20f).toInt(), floor(0.7f *60f * 20f).toInt()) },
        Item.Properties()
            .stacksTo(1)
            .durability(20)
            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .component(DataComponents.USE_COOLDOWN, TeleporterItem.USE_COOLDOWN)
    )

    private fun registerItem(
        name: String,
        itemFactory: (Item.Properties) -> Item,
        properties: Item.Properties
    ): Pair<ResourceKey<Item>, Item> {
        return registerItem(ResourceKey.create(Registries.ITEM, HomeTeleporter.id(name)), itemFactory, properties)
    }

    private fun registerItem(
        key: ResourceKey<Item>,
        itemFactory: (Item.Properties) -> Item,
        properties: Item.Properties
    ): Pair<ResourceKey<Item>, Item> {
        val item = itemFactory(properties.setId(key))
        if (item is BlockItem) {
            item.registerBlocks(Item.BY_BLOCK, item)
        }

        return key to Registry.register(BuiltInRegistries.ITEM, key, item)
    }

    fun initialize() {}
}