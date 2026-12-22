package com.github.auri_f5bde6.home_teleporter

import com.github.auri_f5bde6.home_teleporter.registries.HomeTeleporterAttachments
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.ByIdMap
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.Optional


@JvmRecord
data class TeleporterData(val mode: Mode, val pos: Optional<Vec3>, val endTime: Optional<Int>, val lastShiftStatus: Optional<Boolean>) {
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

    fun with(mode: Mode?=null, pos: Optional<Vec3>?=null, endTime: Optional<Int>?=null, lastShiftStatus: Optional<Boolean>?=null): TeleporterData {
        return TeleporterData(
            mode?:this.mode,
            pos?:this.pos,
            endTime?:this.endTime,
            lastShiftStatus?:this.lastShiftStatus
        )
    }
    fun withEndTime(endTime: Optional<Int>): TeleporterData{
        return with(endTime = endTime)
    }

    fun attachTo(player: ServerPlayer): TeleporterData{
        player.setAttached(HomeTeleporterAttachments.TELEPORTER_ATTACHMENT, this)
        return this
    }

    companion object {
        @JvmField
        val CODEC: Codec<TeleporterData> = RecordCodecBuilder.create { builder ->
            builder.group(
                Mode.CODEC.fieldOf("mode").forGetter(TeleporterData::mode),
                Vec3.CODEC.optionalFieldOf("pos").forGetter(TeleporterData::pos),
                Codec.INT.optionalFieldOf("savedCooldown").forGetter(TeleporterData::endTime),
                Codec.BOOL.optionalFieldOf("lastShiftStatus").forGetter(TeleporterData::lastShiftStatus),
            ).apply(builder, ::TeleporterData)
        }

        @JvmField
        val STREAM_CODEC = StreamCodec.composite(
            Mode.STREAM_CODEC, TeleporterData::mode,
            Vec3.STREAM_CODEC.apply(ByteBufCodecs::optional), TeleporterData::pos,
            ByteBufCodecs.INT.apply(ByteBufCodecs::optional), TeleporterData::endTime,
            ByteBufCodecs.BOOL.apply(ByteBufCodecs::optional), TeleporterData::lastShiftStatus,
            ::TeleporterData
        )
        fun getOrCreate(player: ServerPlayer): TeleporterData {
            return player.getAttachedOrCreate(HomeTeleporterAttachments.TELEPORTER_ATTACHMENT)
        }
    }
}