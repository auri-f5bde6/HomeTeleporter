package com.github.auri_f5bde6.home_teleporter.client.datagen

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator

object HomeTeleporterDataGenerator : DataGeneratorEntrypoint {
	override fun onInitializeDataGenerator(fabricDataGenerator: FabricDataGenerator) {
		val pack = fabricDataGenerator.createPack()
		pack.addProvider(::HomeTeleporterModelProvider)
		pack.addProvider(::HomeTeleporterEnglishLangProvider)
		pack.addProvider(::RecipeGenerator)
		pack.addProvider(::TagsProvider)
	}
}