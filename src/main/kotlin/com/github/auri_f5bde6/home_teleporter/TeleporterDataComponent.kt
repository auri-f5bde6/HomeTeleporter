package com.github.auri_f5bde6.home_teleporter

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.Optional


@JvmRecord
data class TeleporterDataComponent(val mode: Mode, val pos: Optional<Vec3>, val endTime: Optional<Int>, val lastShiftStatus: Optional<Boolean>) {
    enum class Mode : StringRepresentable {
        @JvmField
        Teleport {
            override fun getSerializedName(): String {
                return "Teleport"
            }
        },
        @JvmField
        Setting {
            override fun getSerializedName(): String {
                return "Setting"
            }
        };

        companion object {
            val BY_ID = ByIdMap.continuous(Mode::ordinal, entries.toTypedArray(), ByIdMap.OutOfBoundsStrategy.ZERO)

            @JvmField
            val CODEC = StringRepresentable.fromEnum(Mode::values)

            @JvmField
            val STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Mode::ordinal)
        }
    }

    fun with(mode: Mode?=null, pos: Optional<Vec3>?=null, endTime: Optional<Int>?=null, lastShiftStatus: Optional<Boolean>?=null): TeleporterDataComponent {
        return TeleporterDataComponent(
            mode?:this.mode,
            pos?:this.pos,
            endTime?:this.endTime,
            lastShiftStatus?:this.lastShiftStatus
        )
    }

    companion object {
        @JvmField
        val CODEC: Codec<TeleporterDataComponent> = RecordCodecBuilder.create { builder ->
            builder.group(
                Mode.CODEC.fieldOf("mode").forGetter(TeleporterDataComponent::mode),
                Vec3.CODEC.optionalFieldOf("pos").forGetter(TeleporterDataComponent::pos),
                Codec.INT.optionalFieldOf("savedCooldown").forGetter(TeleporterDataComponent::endTime),
                Codec.BOOL.optionalFieldOf("lastShiftStatus").forGetter(TeleporterDataComponent::lastShiftStatus),
            ).apply(builder, ::TeleporterDataComponent)
        }

        @JvmField
        val STREAM_CODEC = StreamCodec.composite(
            Mode.STREAM_CODEC, TeleporterDataComponent::mode,
            Vec3.STREAM_CODEC.apply(ByteBufCodecs::optional), TeleporterDataComponent::pos,
            ByteBufCodecs.INT.apply(ByteBufCodecs::optional), TeleporterDataComponent::endTime,
            ByteBufCodecs.BOOL.apply(ByteBufCodecs::optional), TeleporterDataComponent::lastShiftStatus,
            ::TeleporterDataComponent
        )

        @JvmStatic
        fun getOrDefault(livingEntity: LivingEntity, hand: InteractionHand): TeleporterDataComponent{
            return getOrDefault(livingEntity.getItemInHand(hand))
        }

        @JvmStatic
        fun getOrDefault(itemStack: ItemStack): TeleporterDataComponent{
            return itemStack.getOrDefault(
                HomeTeleporterComponents.TELEPORTER_COMPONENTS,
                TeleporterDataComponent
                    (Mode.Setting, Optional.empty(), Optional.empty(),Optional.empty())
            )
        }

        @JvmStatic
        fun getMode(itemStack: ItemStack): Mode?{
            return itemStack.get(HomeTeleporterComponents.TELEPORTER_COMPONENTS)?.component1()
        }

        @JvmStatic
        fun set(itemStack: ItemStack, component: TeleporterDataComponent): TeleporterDataComponent{
            itemStack.set(
                HomeTeleporterComponents.TELEPORTER_COMPONENTS,
                component
            )
            return component
        }
    }
}