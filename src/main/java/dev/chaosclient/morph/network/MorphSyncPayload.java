package dev.chaosclient.morph.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * Server-relayed visual morph state. This packet never changes server gameplay state.
 */
public record MorphSyncPayload(UUID playerId, String modelId, String animationId,
                               float scale, boolean active) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("chaosclient", "morph_sync");
    public static final Type<MorphSyncPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, MorphSyncPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeUUID(payload.playerId());
                buffer.writeUtf(payload.modelId(), 128);
                buffer.writeUtf(payload.animationId(), 128);
                buffer.writeFloat(payload.scale());
                buffer.writeBoolean(payload.active());
            },
            buffer -> new MorphSyncPayload(
                    buffer.readUUID(),
                    buffer.readUtf(128),
                    buffer.readUtf(128),
                    buffer.readFloat(),
                    buffer.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
