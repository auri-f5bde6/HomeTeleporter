package com.github.auri_f5bde6.home_teleporter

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

    fun getMode(itemStack: ItemStack): TeleporterDataComponent.Mode {
        return TeleporterDataComponent.getOrDefault(itemStack).component1()
    }

    fun getMode(livingEntity: LivingEntity, hand: InteractionHand): TeleporterDataComponent.Mode {
        return TeleporterDataComponent.getOrDefault(livingEntity, hand).component1()
    }

    override fun getPolymerItem(
        itemStack: ItemStack, context: PacketContext
    ): Item {
        return Items.BOW
    }

    override fun getUseDuration(itemStack: ItemStack, user: LivingEntity): Int {
        (val mode, val pos) = TeleporterDataComponent.getOrDefault(user, user.usedItemHand)

        return when (mode) {
            TeleporterDataComponent.Mode.Teleport -> 10 * 20 // TODO: Scale the time required with distance, perhaps logarithmically?
            TeleporterDataComponent.Mode.Setting -> 3 * 20
        }
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val comp = TeleporterDataComponent.getOrDefault(player, hand)
        if (player.isShiftKeyDown) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS
            }

            val newMode = when (comp.mode) {
                TeleporterDataComponent.Mode.Teleport -> {
                    TeleporterDataComponent.Mode.Setting
                }

                TeleporterDataComponent.Mode.Setting -> {
                    this.removeCooldown(player, player.getItemInHand(hand), comp)
                    TeleporterDataComponent.Mode.Teleport
                }
            }

            TeleporterDataComponent.set(
                player.getItemInHand(hand),
                comp.with(mode = newMode, lastShiftStatus = Optional.empty())
            )
            player.sendOverlayMessage(Component.literal(newMode.name))
            return InteractionResult.SUCCESS
        } else {
            when (comp.mode) {
                TeleporterDataComponent.Mode.Teleport -> {
                    if (comp.pos.isEmpty) {
                        player.sendOverlayMessage(Component.literal("Teleport position not set"))
                    }
                }

                TeleporterDataComponent.Mode.Setting -> {}
            }
            player.startUsingItem(hand)
            return InteractionResult.CONSUME
        }
    }

    override fun finishUsingItem(itemStack: ItemStack, level: Level, entity: LivingEntity): ItemStack {
        if (level.isClientSide || entity !is Player) {
            return ItemStack.EMPTY
        }
        (val mode, val pos) = TeleporterDataComponent.getOrDefault(entity, entity.usedItemHand)

        return when (mode) {
            TeleporterDataComponent.Mode.Teleport -> {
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

            TeleporterDataComponent.Mode.Setting -> {
                TeleporterDataComponent.set(
                    entity.getItemInHand(entity.usedItemHand),
                    TeleporterDataComponent(mode, Optional.of(entity.position()), Optional.empty(), Optional.empty())
                )
                entity.cooldowns.addCooldown(itemStack, Mth.floor(60 * 20.0f))
                entity.sendOverlayMessage(Component.literal("Switch to teleport mode to use (cooldown only for settings)"))
                itemStack
            }
        }
    }

    override fun onUseTick(level: Level, livingEntity: LivingEntity, itemStack: ItemStack, ticksRemaining: Int) {
        if (level.isClientSide || livingEntity !is Player) {
            return
        }

        val secondLeft =
            round((this.getUseDuration(itemStack, livingEntity) - livingEntity.ticksUsingItem) / 20.0 * 10.0) / 10.0
        val mode = getMode(livingEntity, livingEntity.usedItemHand)
        livingEntity.sendOverlayMessage(
            Component.literal(
                when (mode) {
                    TeleporterDataComponent.Mode.Teleport -> "${secondLeft}s until teleporting"
                    TeleporterDataComponent.Mode.Setting -> "${secondLeft}s until confirming setting current position" // TODO: Scale the time required with distance, perhaps logarithmically?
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
        val comp = TeleporterDataComponent.getOrDefault(itemStack)
        when (slot) {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND -> {
                if (owner.isShiftKeyDown){
                    owner.sendOverlayMessage(Component.literal(comp.mode.name))
                }
                if ((owner.isShiftKeyDown != comp.lastShiftStatus.orElse(null)) && comp.mode == TeleporterDataComponent.Mode.Setting) {
                    val comp = TeleporterDataComponent.getOrDefault(itemStack);

                    val newComp = if (owner.isShiftKeyDown) {
                        this.removeCooldown(owner, itemStack, comp)
                    } else {
                        this.reapplyCooldown(owner, itemStack, comp)
                    }

                    TeleporterDataComponent.set(
                        itemStack,
                        (newComp?:return).with(lastShiftStatus = Optional.of(owner.isShiftKeyDown))
                    )
                }
            }

            else -> {}
        }
    }

    private fun reapplyCooldown(player: Player, itemStack: ItemStack, component: TeleporterDataComponent): TeleporterDataComponent? {
        if (component.endTime.isEmpty) {
            return null
        }

        val remainer = component.endTime.get() - (player.cooldowns as ItemCooldownsAccessor).tickCount
        player.cooldowns.addCooldown(itemStack, remainer)
        return TeleporterDataComponent.set(
            itemStack,
            component
        )
    }

    private fun removeCooldown(player: Player, itemStack: ItemStack, component: TeleporterDataComponent): TeleporterDataComponent? {
        val cooldownGroup = player.cooldowns.getCooldownGroup(itemStack)
        val endTime = (player.cooldowns as ItemCooldownDuck).`home_teleporter$getEndTime`(cooldownGroup) ?: return null
        player.cooldowns.removeCooldown(cooldownGroup)
        return TeleporterDataComponent.set(
            itemStack,
            component.with(endTime = Optional.of(endTime))
        )
    }
}