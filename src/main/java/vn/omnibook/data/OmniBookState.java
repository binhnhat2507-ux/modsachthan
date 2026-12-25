package vn.omnibook.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import vn.omnibook.OmniBookMod;

/** Persistent per-player data. Time values are overworld game-time ticks. */
public record OmniBookState(
        int damageLevel,
        int speedLevel,
        int miningLevel,
        long damageEndsAt,
        long damageReadyAt,
        long speedEndsAt,
        long speedReadyAt,
        long miningEndsAt,
        long miningReadyAt,
        long shieldEndsAt,
        long shieldReadyAt,
        long nearDeathEndsAt,
        long nearDeathReadyAt,
        boolean bookGiven,
        long timeStopReadyAt
) {
    public static final Codec<OmniBookState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("damage_level", 1).forGetter(OmniBookState::damageLevel),
            Codec.INT.optionalFieldOf("speed_level", 1).forGetter(OmniBookState::speedLevel),
            Codec.INT.optionalFieldOf("mining_level", 1).forGetter(OmniBookState::miningLevel),
            Codec.LONG.optionalFieldOf("damage_ends_at", 0L).forGetter(OmniBookState::damageEndsAt),
            Codec.LONG.optionalFieldOf("damage_ready_at", 0L).forGetter(OmniBookState::damageReadyAt),
            Codec.LONG.optionalFieldOf("speed_ends_at", 0L).forGetter(OmniBookState::speedEndsAt),
            Codec.LONG.optionalFieldOf("speed_ready_at", 0L).forGetter(OmniBookState::speedReadyAt),
            Codec.LONG.optionalFieldOf("mining_ends_at", 0L).forGetter(OmniBookState::miningEndsAt),
            Codec.LONG.optionalFieldOf("mining_ready_at", 0L).forGetter(OmniBookState::miningReadyAt),
            Codec.LONG.optionalFieldOf("shield_ends_at", 0L).forGetter(OmniBookState::shieldEndsAt),
            Codec.LONG.optionalFieldOf("shield_ready_at", 0L).forGetter(OmniBookState::shieldReadyAt),
            Codec.LONG.optionalFieldOf("near_death_ends_at", 0L).forGetter(OmniBookState::nearDeathEndsAt),
            Codec.LONG.optionalFieldOf("near_death_ready_at", 0L).forGetter(OmniBookState::nearDeathReadyAt),
            Codec.BOOL.optionalFieldOf("book_given", false).forGetter(OmniBookState::bookGiven),
            Codec.LONG.optionalFieldOf("time_stop_ready_at", 0L).forGetter(OmniBookState::timeStopReadyAt)
    ).apply(instance, OmniBookState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OmniBookState> STREAM_CODEC = StreamCodec.of(
            (buffer, state) -> {
                buffer.writeVarInt(state.damageLevel());
                buffer.writeVarInt(state.speedLevel());
                buffer.writeVarInt(state.miningLevel());
                buffer.writeVarLong(state.damageEndsAt());
                buffer.writeVarLong(state.damageReadyAt());
                buffer.writeVarLong(state.speedEndsAt());
                buffer.writeVarLong(state.speedReadyAt());
                buffer.writeVarLong(state.miningEndsAt());
                buffer.writeVarLong(state.miningReadyAt());
                buffer.writeVarLong(state.shieldEndsAt());
                buffer.writeVarLong(state.shieldReadyAt());
                buffer.writeVarLong(state.nearDeathEndsAt());
                buffer.writeVarLong(state.nearDeathReadyAt());
                buffer.writeBoolean(state.bookGiven());
                buffer.writeVarLong(state.timeStopReadyAt());
            },
            buffer -> new OmniBookState(
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readBoolean(), buffer.readVarLong()
            )
    );

    public static AttachmentType<OmniBookState> TYPE;

    public static void register() {
        TYPE = AttachmentRegistry.create(OmniBookMod.id("player_state"), builder ->
                builder.persistent(CODEC)
                        .copyOnDeath()
                        .initializer(OmniBookState::defaults)
                        .syncWith(STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
        );
    }

    public static OmniBookState defaults() {
        return new OmniBookState(1, 1, 1,
                0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, false, 0L);
    }

    public OmniBookState withDamageLevel(int value) {
        return new OmniBookState(value, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState withSpeedLevel(int value) {
        return new OmniBookState(damageLevel, value, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState withMiningLevel(int value) {
        return new OmniBookState(damageLevel, speedLevel, value,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState withBookGiven(boolean value) {
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, value, timeStopReadyAt);
    }

    public OmniBookState withTimeStopReadyAt(long value) {
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, value);
    }

    public OmniBookState startDamage(long now) {
        long end = now + 500L * 20L;
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                end, end + 60L * 20L, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState startSpeed(long now) {
        long end = now + 500L * 20L;
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, end, end + 60L * 20L,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState startMining(long now) {
        long end = now + 500L * 20L;
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                end, end + 60L * 20L, shieldEndsAt, shieldReadyAt,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public OmniBookState startShield(long now) {
        long end = now + 200L * 20L;
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, end, end + 100L * 20L,
                nearDeathEndsAt, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    /** 30 seconds of invincibility; the 15 minute cooldown starts when it ends. */
    public OmniBookState startNearDeath(long now) {
        long end = now + 30L * 20L;
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                end, end + 15L * 60L * 20L, bookGiven, timeStopReadyAt);
    }

    /** Ends the invincibility early and keeps the cooldown. */
    public OmniBookState endNearDeath(long now) {
        return new OmniBookState(damageLevel, speedLevel, miningLevel,
                damageEndsAt, damageReadyAt, speedEndsAt, speedReadyAt,
                miningEndsAt, miningReadyAt, shieldEndsAt, shieldReadyAt,
                now, nearDeathReadyAt, bookGiven, timeStopReadyAt);
    }

    public boolean nearDeathActive(long now) { return now < nearDeathEndsAt; }
    public boolean damageActive(long now) { return now < damageEndsAt; }
    public boolean speedActive(long now) { return now < speedEndsAt; }
    public boolean miningActive(long now) { return now < miningEndsAt; }
    public boolean shieldActive(long now) { return now < shieldEndsAt; }
}
