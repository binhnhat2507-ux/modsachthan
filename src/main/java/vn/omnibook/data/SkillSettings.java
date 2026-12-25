package vn.omnibook.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import vn.omnibook.OmniBookMod;

/** Special-skill ranges saved per player and synced to their client. The legacy uy_radius save key is retained for compatibility. */
public record SkillSettings(int timeStopRadius, int riftDistance) {
    public static final SkillSettings DEFAULT = new SkillSettings(20, 10);

    public static final Codec<SkillSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("uy_radius", 20).forGetter(SkillSettings::timeStopRadius),
            Codec.INT.optionalFieldOf("rift_distance", 10).forGetter(SkillSettings::riftDistance)
    ).apply(instance, SkillSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkillSettings> STREAM_CODEC = StreamCodec.of(
            (buffer, value) -> {
                buffer.writeVarInt(value.timeStopRadius());
                buffer.writeVarInt(value.riftDistance());
            },
            buffer -> new SkillSettings(buffer.readVarInt(), buffer.readVarInt()));

    public static AttachmentType<SkillSettings> TYPE;

    public static void register() {
        TYPE = AttachmentRegistry.create(OmniBookMod.id("skill_settings"), builder ->
                builder.persistent(CODEC)
                        .copyOnDeath()
                        .syncWith(STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));
    }
}
