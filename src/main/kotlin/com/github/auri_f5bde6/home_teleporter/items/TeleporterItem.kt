package com.github.auri_f5bde6.home_teleporter.items

import com.github.auri_f5bde6.home_teleporter.HomeTeleporter
import com.github.auri_f5bde6.home_teleporter.ItemCooldownDuck
import com.github.auri_f5bde6.home_teleporter.TeleporterData
import com.github.auri_f5bde6.home_teleporter.TranslationKey
import eu.pb4.polymer.core.api.item.PolymerItem
import com.github.auri_f5bde6.home_teleporter.mixin.accessors.ItemCooldownsAccessor
import net.fabricmc.fabric.api.networking.v1.context.PacketContext
import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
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
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.component.UseCooldown
import net.minecraft.world.level.Level
import java.util.Optional
import kotlin.math.round

class TeleporterItem(
    properties: Properties,
    val settingCooldown: Int,
    val teleportCooldown: Int,
    val settingUseDuration: Int,
    val teleportUseDuration: Int
) : Item(properties), PolymerItem {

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

        (val mode) = TeleporterData.getOrCreate(user)

        return when (mode) {
            TeleporterData.Mode.Teleport -> teleportUseDuration // TODO: Scale the time required with distance, perhaps logarithmically?
            TeleporterData.Mode.Setting -> settingUseDuration
        }
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        if (player !is ServerPlayer) {
            return InteractionResult.PASS
        }

        var comp = TeleporterData.getOrCreate(player)
        if (player.isShiftKeyDown) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS
            }

            val newMode = when (comp.mode) {
                TeleporterData.Mode.Teleport -> {
                    saveCooldown(player, comp)
                    TeleporterData.Mode.Setting
                }

                TeleporterData.Mode.Setting -> {
                    saveCooldown(player, comp)
                    TeleporterData.Mode.Teleport
                }
            }

            player.getItemInHand(hand).set(DataComponents.LORE, getLore(newMode))
            comp = comp.with(mode = newMode, lastShiftStatus = Optional.empty())
            comp = reapplyCooldown(player, comp) ?: comp
            comp.attachTo(player)
            player.sendOverlayMessage(TranslationKey.from(newMode).get().withColor(0x73C7BF))
            return InteractionResult.SUCCESS
        } else {
            when (comp.mode) {
                TeleporterData.Mode.Teleport -> {
                    if (comp.pos.isEmpty) {
                        player.sendOverlayMessage(TranslationKey.POSITION_UNSET.get())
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
        val comp = TeleporterData.getOrCreate(entity)

        return when (comp.mode) {
            TeleporterData.Mode.Teleport -> {
                if (comp.pos.isEmpty) {
                    HomeTeleporter.LOGGER.debug("Trying to teleport to Optional.EMPTY huh ...")
                    itemStack
                } else {
                    val pos = comp.pos.get()
                    entity.teleportTo(pos.x, pos.y, pos.z)
                    level.levelEvent(2003, entity.blockPosition(), 0)
                    val new = itemStack.copy()
                    new.damageValue += 1
                    entity.cooldowns.addCooldown(COOLDOWN_GROUP, teleportCooldown)
                    new
                }
            }

            TeleporterData.Mode.Setting -> {
                comp.with(pos = Optional.of(entity.position())).attachTo(entity)
                entity.cooldowns.addCooldown(COOLDOWN_GROUP, settingCooldown)
                entity.sendOverlayMessage(TranslationKey.SETTING_COOLDOWN.get())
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
            when (mode) {
                TeleporterData.Mode.Teleport -> TranslationKey.TELEPORT_COUNTDOWN.get(secondLeft)
                TeleporterData.Mode.Setting -> TranslationKey.SETTING_COUNTDOWN.get(secondLeft)
            }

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

        val lore = itemStack.get(DataComponents.LORE)
        if (lore == null || lore.lines.isEmpty()) {
            itemStack.set(DataComponents.LORE, getLore(comp.mode))
        }

        when (slot) {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND -> {
                if (owner.isShiftKeyDown) {
                    owner.sendOverlayMessage(TranslationKey.from(comp.mode).get().withColor(0x73C7BF))
                }
                if ((owner.isShiftKeyDown != comp.lastShiftStatus.orElse(null))) {
                    val comp = TeleporterData.getOrCreate(owner)

                    val newComp = if (owner.isShiftKeyDown) {
                        saveCooldown(owner, comp)
                    } else {
                        reapplyCooldown(owner, comp)
                    }

                    (newComp ?: return).with(lastShiftStatus = Optional.of(owner.isShiftKeyDown)).attachTo(owner)
                }
            }

            else -> {}
        }
    }

    companion object {
        val COOLDOWN_GROUP = HomeTeleporter.id("teleporter_cooldown")

        val USE_COOLDOWN = UseCooldown(
            // The cooldown here is just a placeholder,
            // this is the only way to have to trick the client into respecting COUNTDOWN_GROUP
            // (ItemStacksMixin disable the application of this number)
            0.01f,
            Optional.of(COOLDOWN_GROUP)
        )

        fun reapplyCooldown(
            player: ServerPlayer, component: TeleporterData
        ): TeleporterData? {
            val f = when (component.mode) {
                TeleporterData.Mode.Teleport -> TeleporterData::teleportingCooldown
                TeleporterData.Mode.Setting -> TeleporterData::settingCooldown
            }

            val cooldown = f(component)
            if (cooldown.isEmpty) {
                return null
            }
            (val savedAt, val remainder) = cooldown.get()

            val final = if (savedAt.isPresent) {
                val tickElapsed = (player.cooldowns as ItemCooldownsAccessor).tickCount - savedAt.get()
                if (tickElapsed >= remainder) {
                    return component
                }
                remainder - tickElapsed
            } else {
                remainder
            }

            player.cooldowns.addCooldown(COOLDOWN_GROUP, final)
            return component.attachTo(player)
        }

        fun saveCooldown(
            player: ServerPlayer, component: TeleporterData
        ): TeleporterData? {
            val endTime =
                (player.cooldowns as ItemCooldownDuck).`home_teleporter$getEndTime`(COOLDOWN_GROUP) ?: return null
            val tickCount = (player.cooldowns as ItemCooldownsAccessor).tickCount
            if (endTime <= tickCount) {
                return null
            }
            player.cooldowns.removeCooldown(COOLDOWN_GROUP)

            val f = when (component.mode) {
                TeleporterData.Mode.Teleport -> component::withTeleportingCooldown
                TeleporterData.Mode.Setting -> component::withSettingCooldown
            }

            return f(Optional.of(TeleporterData.Cooldown(Optional.of(tickCount), endTime - tickCount))).attachTo(
                player
            )
        }
        fun getLore(mode: TeleporterData.Mode): ItemLore{
            return ItemLore(
                listOf(
                    TranslationKey.HOWTO_TOOLTIP.get().setStyle(Style.EMPTY.withItalic(false)).withColor(0x73C7BF),
                    TranslationKey.from(mode).get().append(TranslationKey.MODE.get()).append(Component.literal(":")).setStyle(Style.EMPTY.withItalic(false)).withColor(0x73C7BF),
                    when (mode) {
                        TeleporterData.Mode.Teleport -> TranslationKey.TELEPORT_TOOLTIP
                        TeleporterData.Mode.Setting -> TranslationKey.SETTING_TOOLTIP
                    }.get().setStyle(Style.EMPTY.withItalic(false)).withColor(0x73C7BF)
                )
            )
        }
    }

}