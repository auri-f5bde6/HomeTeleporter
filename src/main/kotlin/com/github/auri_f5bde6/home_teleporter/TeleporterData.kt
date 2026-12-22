package com.github.auri_f5bde6.home_teleporter

import com.github.auri_f5bde6.home_teleporter.registries.HomeTeleporterAttachments
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.ByIdMap
import net.minecraft.util.StringRepresentable
import net.minecraft.world.phys.Vec3
import java.util.Optional


// TODO: Refactor into multiple small attachments
@JvmRecord
data class TeleporterData(
    val mode: Mode,
    val pos: Optional<Vec3>,
    val settingCooldown: Optional<Cooldown>,
    val teleportingCooldown: Optional<Cooldown>,
    val lastShiftStatus: Optional<Boolean>
) {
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


    /// savedAt should only ever be empty if the player have logged out, should be filled at all time when player is online
    @JvmRecord
    data class Cooldown(val savedAt: Optional<Int>, val remainder: Int){
        fun with(savedAt: Optional<Int>?=null, remainder: Int?=null): Cooldown{
            return Cooldown(
                savedAt?:this.savedAt,
                remainder?:this.remainder
            )
        }

        companion object{
            @JvmField
            val CODEC = RecordCodecBuilder.create { builder->
                builder.group(
                    Codec.INT.optionalFieldOf("savedAt").forGetter(Cooldown::savedAt),
                    Codec.INT.fieldOf("remainder").forGetter(Cooldown::remainder)
                ).apply(builder, ::Cooldown)
            }

            fun setSavedAt(cooldown: Optional<Cooldown>, savedAt: Optional<Int>): Optional<Cooldown>{
                return cooldown.map{c -> Cooldown(savedAt, c.remainder) }
            }
            fun setSavedAt(cooldown: Optional<Cooldown>, savedAt: Int): Optional<Cooldown>{
                return setSavedAt(cooldown, Optional.of(savedAt))
            }
        }
    }

    fun with(
        mode: Mode? = null,
        pos: Optional<Vec3>? = null,
        settingCooldown: Optional<Cooldown>? = null,
        teleportingCooldown: Optional<Cooldown>? = null,
        lastShiftStatus: Optional<Boolean>? = null
    ): TeleporterData {
        return TeleporterData(
            mode ?: this.mode,
            pos ?: this.pos,
            settingCooldown ?: this.settingCooldown,
            teleportingCooldown ?: this.teleportingCooldown,
            lastShiftStatus ?: this.lastShiftStatus
        )
    }

    fun withSettingCooldown(settingCooldown: Optional<Cooldown>): TeleporterData {
        return with(settingCooldown = settingCooldown)
    }
    fun withTeleportingCooldown(teleportingCooldown: Optional<Cooldown>): TeleporterData {
        return with(teleportingCooldown = teleportingCooldown)
    }

    fun attachTo(player: ServerPlayer): TeleporterData {
        player.setAttached(HomeTeleporterAttachments.TELEPORTER_ATTACHMENT, this)
        return this
    }

    companion object {
        @JvmField
        val CODEC: Codec<TeleporterData> = RecordCodecBuilder.create { builder ->
            builder.group(
                Mode.CODEC.fieldOf("mode").forGetter(TeleporterData::mode),
                Vec3.CODEC.optionalFieldOf("pos").forGetter(TeleporterData::pos),
                Cooldown.CODEC.optionalFieldOf("settingCooldown").forGetter(TeleporterData::settingCooldown),
                Cooldown.CODEC.optionalFieldOf("teleportingCooldown").forGetter(TeleporterData::teleportingCooldown),
                Codec.BOOL.optionalFieldOf("lastShiftStatus").forGetter(TeleporterData::lastShiftStatus),
            ).apply(builder, ::TeleporterData)
        }

        /*@JvmField
        val STREAM_CODEC = StreamCodec.composite(
            Mode.STREAM_CODEC, TeleporterData::mode,
            Vec3.STREAM_CODEC.apply(ByteBufCodecs::optional), TeleporterData::pos,
            ByteBufCodecs.INT.apply(ByteBufCodecs::optional), TeleporterData::settingEndTime,
            ByteBufCodecs.INT.apply(ByteBufCodecs::optional), TeleporterData::teleportEndTime,
            ByteBufCodecs.BOOL.apply(ByteBufCodecs::optional), TeleporterData::lastShiftStatus,
            ::TeleporterData
        )*/

        fun getOrCreate(player: ServerPlayer): TeleporterData {
            return player.getAttachedOrCreate(HomeTeleporterAttachments.TELEPORTER_ATTACHMENT)
        }
    }
}