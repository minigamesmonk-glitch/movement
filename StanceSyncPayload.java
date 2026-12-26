package com.tacticalmovement.network;

import com.tacticalmovement.TacticalMovement;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Server to client: the authoritative stance.
 *
 * <p>Needed because the client's own tick calls vanilla's pose update, which
 * would otherwise overwrite the pose the server sent and make the stance look
 * like it never changed. The server answers every request — accepted or
 * rejected — so the client always converges within a tick.
 */
public record StanceSyncPayload(byte stance) implements CustomPayload {
    public static final CustomPayload.Id<StanceSyncPayload> ID =
            new CustomPayload.Id<>(TacticalMovement.id("stance_sync"));

    public static final PacketCodec<RegistryByteBuf, StanceSyncPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, StanceSyncPayload::stance, StanceSyncPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
