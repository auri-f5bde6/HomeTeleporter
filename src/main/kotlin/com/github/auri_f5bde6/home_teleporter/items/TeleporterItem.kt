package com.github.auri_f5bde6.home_teleporter.items

import com.github.auri_f5bde6.home_teleporter.HomeTeleporter
import com.github.auri_f5bde6.home_teleporter.ItemCooldownDuck
import com.github.auri_f5bde6.home_teleporter.TeleporterData
import eu.pb4.polymer.core.api.item.PolymerItem
import com.github.auri_f5bde6.home_teleporter.mixin.accessors.ItemCooldownsAccessor
import net.fabricmc.fabric.api.networking.v1.context.PacketContext
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import java.util.Optional
import kotlin.math.round

class TeleporterItem(properties: Properties) : Item(properties), PolymerItem {

    fun getMode(player: ServerPlayer): TeleporterData.Mode {
        return TeleporterData.getOrCreate(player).component1()
    }

    override fun getPolymerItem(
        itemStack: ItemStack, context: PacketContext
    ): Item {
        return Items.BOW
    }

    override fun getUseDuration(itemStack: ItemStack, user: LivingEntity): Int {
        if (user !is ServerPlayer) {
            return 0
        }

        (val mode, val pos) = TeleporterData.getOrCreate(user)

        return when (mode) {
            TeleporterData.Mode.Teleport -> 10 * 20 // TODO: Scale the time required with distance, perhaps logarithmically?
            TeleporterData.Mode.Setting -> 3 * 20
        }
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        if (player !is ServerPlayer) {
            return InteractionResult.PASS
        }

        val comp = TeleporterData.getOrCreate(player)
        if (player.isShiftKeyDown) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS
            }

            val newMode = when (comp.mode) {
                TeleporterData.Mode.Teleport -> {
                    TeleporterData.Mode.Setting
                }

                TeleporterData.Mode.Setting -> {
                    this.removeSettingCooldown(player, player.getItemInHand(hand), comp)
                    TeleporterData.Mode.Teleport
                }
            }


            comp.with(mode = newMode, lastShiftStatus = Optional.empty()).attachTo(player)

            player.sendOverlayMessage(Component.literal(newMode.name))
            return InteractionResult.SUCCESS
        } else {
            when (comp.mode) {
                TeleporterData.Mode.Teleport -> {
                    if (comp.pos.isEmpty) {
                        player.sendOverlayMessage(Component.literal("Teleport position not set"))
                    }
                }

                TeleporterData.Mode.Setting -> {}
            }
            player.startUsingItem(hand)
            return InteractionResult.CONSUME
        }
    }

    override fun finishUsingItem(itemStack: ItemStack, level: Level, entity: LivingEntity): ItemStack {
        if (level.isClientSide || entity !is ServerPlayer) {
            return ItemStack.EMPTY
        }
        (val mode, val pos) = TeleporterData.getOrCreate(entity)

        return when (mode) {
            TeleporterData.Mode.Teleport -> {
                if (pos.isEmpty) {
                    HomeTeleporter.LOGGER.debug("Trying to teleport to Optional.EMPTY huh ...")
                    itemStack
                } else {
                    val pos = pos.get()
                    entity.teleportTo(pos.x, pos.y, pos.z)
                    level.levelEvent(2003, entity.blockPosition(), 0)
                    ItemStack.EMPTY
                }
            }

            TeleporterData.Mode.Setting -> {
                TeleporterData(
                    mode, Optional.of(entity.position()), Optional.empty(), Optional.empty()
                ).attachTo(entity)
                entity.cooldowns.addCooldown(itemStack, Mth.floor(60 * 20.0f))
                entity.sendOverlayMessage(Component.literal("Switch to teleport mode to use (cooldown only for settings)"))
                itemStack
            }
        }
    }

    override fun onUseTick(level: Level, livingEntity: LivingEntity, itemStack: ItemStack, ticksRemaining: Int) {
        if (level.isClientSide || livingEntity !is ServerPlayer) {
            return
        }

        val secondLeft =
            round((this.getUseDuration(itemStack, livingEntity) - livingEntity.ticksUsingItem) / 20.0 * 10.0) / 10.0
        val mode = getMode(livingEntity)
        livingEntity.sendOverlayMessage(
            Component.literal(
                when (mode) {
                    TeleporterData.Mode.Teleport -> "${secondLeft}s until teleporting"
                    TeleporterData.Mode.Setting -> "${secondLeft}s until confirming setting current position" // TODO: Scale the time required with distance, perhaps logarithmically?
                }
            )
        )
    }

    override fun getUseAnimation(itemStack: ItemStack): ItemUseAnimation {
        return ItemUseAnimation.BOW
    }

    override fun inventoryTick(itemStack: ItemStack, level: ServerLevel, owner: Entity, slot: EquipmentSlot?) {
        if (level.isClientSide || owner !is ServerPlayer) {
            return
        }
        val comp = TeleporterData.getOrCreate(owner)
        when (slot) {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND -> {
                if (owner.isShiftKeyDown) {
                    owner.sendOverlayMessage(Component.literal(comp.mode.name))
                }
                if ((owner.isShiftKeyDown != comp.lastShiftStatus.orElse(null)) && comp.mode == TeleporterData.Mode.Setting) {
                    val comp = TeleporterData.getOrCreate(owner);

                    val newComp = if (owner.isShiftKeyDown) {
                        this.removeSettingCooldown(owner, itemStack, comp)
                    } else {
                        this.reapplySettingCooldown(owner, itemStack, comp)
                    }

                    (newComp ?: return).with(lastShiftStatus = Optional.of(owner.isShiftKeyDown)).attachTo(owner)
                }
            }

            else -> {}
        }
    }


    private fun reapplyCooldown(
        endTime: (TeleporterData) -> Optional<Int>,
        player: ServerPlayer,
        itemStack: ItemStack,
        component: TeleporterData
    ): TeleporterData? {
        if (endTime(component).isEmpty) {
            return null
        }

        val remainer = endTime(component).get() - (player.cooldowns as ItemCooldownsAccessor).tickCount
        player.cooldowns.addCooldown(itemStack, remainer)
        return component.attachTo(player)
    }

    private fun reapplySettingCooldown(
        player: ServerPlayer, itemStack: ItemStack, component: TeleporterData
    ): TeleporterData? {
        return reapplyCooldown(TeleporterData::endTime, player, itemStack, component)
    }

    private fun removeCooldown(
        f: (Optional<Int>) -> TeleporterData,
        player: ServerPlayer,
        itemStack: ItemStack
    ): TeleporterData? {
        val cooldownGroup = player.cooldowns.getCooldownGroup(itemStack)
        val endTime = (player.cooldowns as ItemCooldownDuck).`home_teleporter$getEndTime`(cooldownGroup) ?: return null
        player.cooldowns.removeCooldown(cooldownGroup)
        return f(Optional.of(endTime)).attachTo(player)
    }

    private fun removeSettingCooldown(
        player: ServerPlayer,
        itemStack: ItemStack,
        component: TeleporterData
    ): TeleporterData? {
        return removeCooldown(component::withEndTime, player, itemStack)
    }
}