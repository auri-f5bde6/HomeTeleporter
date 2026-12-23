package com.github.auri_f5bde6.home_teleporter.client.datagen

import com.github.auri_f5bde6.home_teleporter.HomeTeleporterItems
import com.github.auri_f5bde6.home_teleporter.ItemTags
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class TagsProvider(
    output: FabricPackOutput,registriesFuture: CompletableFuture<HolderLookup.Provider>
) : FabricTagsProvider.ItemTagsProvider(output,registriesFuture) {
    override fun addTags(registries: HolderLookup.Provider) {
        builder(ItemTags.TELEPORTER)
            .add(HomeTeleporterItems.ENHANCED_TELEPORTER.component1())
            .add(HomeTeleporterItems.TELEPORTER.component1())
    }
}