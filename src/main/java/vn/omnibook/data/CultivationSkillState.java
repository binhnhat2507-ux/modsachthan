package vn.omnibook.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import vn.omnibook.OmniBookMod;

/** Persistent and client-synced timers for the four additional cultivation skills. */
public record CultivationSkillState(
        long trackingEndsAt,
        long trackingReadyAt,
        long executionReadyAt,
        long stealthEndsAt,
        long stealthReadyAt,
        long restorationEndsAt,
        long restorationReadyAt
) {
    public static final CultivationSkillState DEFAULT = new CultivationSkillState(
            0L, 0L, 0L, 0L, 0L, 0L, 0L);

    public static final Codec<CultivationSkillState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.optionalFieldOf("tracking_ends_at", 0L).forGetter(CultivationSkillState::trackingEndsAt),
            Codec.LONG.optionalFieldOf("tracking_ready_at", 0L).forGetter(CultivationSkillState::trackingReadyAt),
            Codec.LONG.optionalFieldOf("execution_ready_at", 0L).forGetter(CultivationSkillState::executionReadyAt),
            Codec.LONG.optionalFieldOf("stealth_ends_at", 0L).forGetter(CultivationSkillState::stealthEndsAt),
            Codec.LONG.optionalFieldOf("stealth_ready_at", 0L).forGetter(CultivationSkillState::stealthReadyAt),
            Codec.LONG.optionalFieldOf("restoration_ends_at", 0L).forGetter(CultivationSkillState::restorationEndsAt),
            Codec.LONG.optionalFieldOf("restoration_ready_at", 0L).forGetter(CultivationSkillState::restorationReadyAt)
    ).apply(instance, CultivationSkillState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CultivationSkillState> STREAM_CODEC = StreamCodec.of(
            (buffer, state) -> {
                buffer.writeVarLong(state.trackingEndsAt());
                buffer.writeVarLong(state.trackingReadyAt());
                buffer.writeVarLong(state.executionReadyAt());
                buffer.writeVarLong(state.stealthEndsAt());
                buffer.writeVarLong(state.stealthReadyAt());
                buffer.writeVarLong(state.restorationEndsAt());
                buffer.writeVarLong(state.restorationReadyAt());
            },
            buffer -> new CultivationSkillState(
                    buffer.readVarLong(), buffer.readVarLong(), buffer.readVarLong(),
                    buffer.readVarLong(), buffer.readVarLong(), buffer.readVarLong(), buffer.readVarLong())
    );

    public static AttachmentType<CultivationSkillState> TYPE;

    public static void register() {
        TYPE = AttachmentRegistry.create(OmniBookMod.id("cultivation_skill_state"), builder ->
                builder.persistent(CODEC)
                        .copyOnDeath()
                        .initializer(() -> DEFAULT)
                        .syncWith(STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));
    }

    public CultivationSkillState startTracking(long now) {
        long end = now + 50L * 20L;
        return new CultivationSkillState(end, end + 20L * 20L, executionReadyAt,
                stealthEndsAt, stealthReadyAt, restorationEndsAt, restorationReadyAt);
    }

    public CultivationSkillState startExecution(long now) {
        return new CultivationSkillState(trackingEndsAt, trackingReadyAt, now + 30L * 20L,
                stealthEndsAt, stealthReadyAt, restorationEndsAt, restorationReadyAt);
    }

    public CultivationSkillState startStealth(long now) {
        long end = now + 100L * 20L;
        return new CultivationSkillState(trackingEndsAt, trackingReadyAt, executionReadyAt,
                end, end + 50L * 20L, restorationEndsAt, restorationReadyAt);
    }

    public CultivationSkillState startRestoration(long now) {
        long end = now + 200L * 20L;
        return new CultivationSkillState(trackingEndsAt, trackingReadyAt, executionReadyAt,
                stealthEndsAt, stealthReadyAt, end, end + 50L * 20L);
    }

    public boolean trackingActive(long now) { return now < trackingEndsAt; }
    public boolean stealthActive(long now) { return now < stealthEndsAt; }
    public boolean restorationActive(long now) { return now < restorationEndsAt; }
}
