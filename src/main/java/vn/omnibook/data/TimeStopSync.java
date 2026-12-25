package vn.omnibook.data;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import vn.omnibook.OmniBookMod;

/** Ephemeral time-stop zone data synced to every client; deliberately not persisted. */
public record TimeStopSync(
        boolean active,
        double centerX,
        double centerY,
        double centerZ,
        int radius,
        long expiresAt
) {
    public static final TimeStopSync INACTIVE = new TimeStopSync(false, 0.0, 0.0, 0.0, 0, 0L);

    public static final StreamCodec<RegistryFriendlyByteBuf, TimeStopSync> STREAM_CODEC = StreamCodec.of(
            (buffer, value) -> {
                buffer.writeBoolean(value.active());
                buffer.writeDouble(value.centerX());
                buffer.writeDouble(value.centerY());
                buffer.writeDouble(value.centerZ());
                buffer.writeVarInt(value.radius());
                buffer.writeVarLong(value.expiresAt());
            },
            buffer -> new TimeStopSync(
                    buffer.readBoolean(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readVarInt(),
                    buffer.readVarLong()
            )
    );

    public static AttachmentType<TimeStopSync> TYPE;

    public static void register() {
        TYPE = AttachmentRegistry.create(OmniBookMod.id("time_stop_sync"), builder -> builder
                .initializer(() -> INACTIVE)
                .syncWith(STREAM_CODEC, AttachmentSyncPredicate.all()));
    }

    public static TimeStopSync active(double x, double y, double z, int radius, long expiresAt) {
        return new TimeStopSync(true, x, y, z, radius, expiresAt);
    }
}
