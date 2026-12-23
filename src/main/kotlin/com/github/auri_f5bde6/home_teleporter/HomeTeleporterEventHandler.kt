package com.github.auri_f5bde6.home_teleporter

import com.github.auri_f5bde6.home_teleporter.items.TeleporterItem
import com.github.auri_f5bde6.home_teleporter.mixin.accessors.ItemCooldownsAccessor
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.networking.v1.PacketSender
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.ServerGamePacketListenerImpl
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import java.util.*

// Janky workaround for MC-111801
object HomeTeleporterEventHandler {

    fun onPlayerReady(listener: ServerGamePacketListenerImpl, sender: PacketSender, server: MinecraftServer) {
        val player = listener.player
        val cooldowns = player.cooldowns
        val tickCount =(cooldowns as ItemCooldownsAccessor).tickCount
        var comp = TeleporterData.getOrCreate(player)

        comp = comp.with(
            settingCooldown = TeleporterData.Cooldown.setSavedAt( comp.settingCooldown, tickCount),
            teleportingCooldown = TeleporterData.Cooldown.setSavedAt(comp.teleportingCooldown, tickCount),
        )

        // Apply the cooldown of current mode
        TeleporterItem.reapplyCooldown(player, HomeTeleporterItems.TELEPORTER.defaultInstance, comp)
    }

    fun onPlayDisconnect(listener: ServerGamePacketListenerImpl, server: MinecraftServer) {
        val player = listener.player
        val cooldowns = player.cooldowns
        val tickCount =(cooldowns as ItemCooldownsAccessor).tickCount
        var comp = TeleporterData.getOrCreate(player)

        // Save the current cooldown onto attachment
        TeleporterItem.saveCooldown(player, HomeTeleporterItems.TELEPORTER.defaultInstance, comp)

        comp = comp.with(
            settingCooldown = TeleporterData.Cooldown.setSavedAt(comp.settingCooldown, Optional.empty()),
            teleportingCooldown = TeleporterData.Cooldown.setSavedAt(comp.teleportingCooldown, Optional.empty()),
        )
    }

    fun afterDamage(
        entity: LivingEntity,
        source: DamageSource,
        baseDamageTaken: Float,
        damageTaken: Float,
        blocked: Boolean
    ){
        if (entity !is ServerPlayer) {
            return
        }

        if (entity.isUsingItem && entity.getItemInHand(entity.usedItemHand).`is`(HomeTeleporterItems.TELEPORTER)){
            entity.stopUsingItem()
        }
    }


    fun initialize() {
        ServerPlayConnectionEvents.JOIN.register(ServerPlayConnectionEvents.Join(::onPlayerReady))
        ServerPlayConnectionEvents.DISCONNECT.register(ServerPlayConnectionEvents.Disconnect(::onPlayDisconnect))
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ServerLivingEntityEvents.AfterDamage(::afterDamage))
    }
}