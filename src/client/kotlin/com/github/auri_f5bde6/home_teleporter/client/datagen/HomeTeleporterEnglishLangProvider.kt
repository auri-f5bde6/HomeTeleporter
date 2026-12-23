package com.github.auri_f5bde6.home_teleporter.client.datagen

import com.github.auri_f5bde6.home_teleporter.HomeTeleporterItems
import com.github.auri_f5bde6.home_teleporter.TranslationKey
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class HomeTeleporterEnglishLangProvider(output: FabricPackOutput, registryLookup: CompletableFuture<HolderLookup.Provider>): FabricLanguageProvider(output, "en_us", registryLookup) {
    override fun generateTranslations(
        registryLookup: HolderLookup.Provider,
        translationBuilder: TranslationBuilder
    ) {
        translationBuilder.add(HomeTeleporterItems.TELEPORTER.component2(), "Basic Teleporter")
        translationBuilder.add(HomeTeleporterItems.ENHANCED_TELEPORTER.component2(), "Enhanced Teleporter")

        translationBuilder.add(TranslationKey.SETTING_COOLDOWN, "Switch to teleport mode to use (cooldown only for settings)")

        translationBuilder.add(TranslationKey.POSITION_UNSET, "Teleport position not set")

        translationBuilder.add(TranslationKey.TELEPORT_COUNTDOWN,"%ss until teleporting")
        translationBuilder.add(TranslationKey.SETTING_COUNTDOWN, "%ss until confirming setting current position")

        translationBuilder.add(TranslationKey.TELEPORT_MODE, "Teleport")
        translationBuilder.add(TranslationKey.SETTING_MODE, "Setting")
    }
}

fun FabricLanguageProvider.TranslationBuilder.add(
    translationKey: TranslationKey,
    string: String
) {
    add(translationKey.key, string)
}