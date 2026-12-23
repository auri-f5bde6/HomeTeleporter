package com.github.auri_f5bde6.home_teleporter.client.datagen

import com.github.auri_f5bde6.home_teleporter.HomeTeleporterItems
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.model.ModelTemplate
import net.minecraft.client.data.models.model.ModelTemplates

class HomeTeleporterModelProvider(output: FabricPackOutput) : FabricModelProvider(output) {
    override fun generateBlockStateModels(blockModelGenerators: BlockModelGenerators) {

    }

    override fun generateItemModels(itemModelGenerators: ItemModelGenerators) {
        itemModelGenerators.generateFlatItem(HomeTeleporterItems.TELEPORTER, ModelTemplates.FLAT_ITEM)
    }

    override fun getName(): String {
        return "HomeTeleporterModelProvider"
    }
}