package com.github.auri_f5bde6.home_teleporter.registries

import com.github.auri_f5bde6.home_teleporter.HomeTeleporter
import com.github.auri_f5bde6.home_teleporter.TeleporterData
import com.github.auri_f5bde6.home_teleporter.TeleporterData.Mode
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import java.util.Optional

object HomeTeleporterAttachments {
    val TELEPORTER_ATTACHMENT = AttachmentRegistry.create(
        HomeTeleporter.id("teleporter")
    ) { builder ->
        builder.initializer {
                TeleporterData(Mode.Setting, Optional.empty(), Optional.empty(), Optional.empty() ,Optional.empty())
            }.persistent(TeleporterData.CODEC).copyOnDeath()
    }
}