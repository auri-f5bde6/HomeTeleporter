package com.github.auri_f5bde6.home_teleporter

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object HomeTeleporter : ModInitializer {
	const val MOD_ID: String = "home-teleporter"

	val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
		HomeTeleporterComponents.initialize()
		HomeTeleporterItems.initialize()
		HomeTeleporterEventHandler.initialize()
		PolymerResourcePackUtils.addModAssets(MOD_ID)
	}

	fun id(path: String): Identifier
		= Identifier.fromNamespaceAndPath(MOD_ID, path)
}
