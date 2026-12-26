package com.tacticalmovement.network;

import com.tacticalmovement.TacticalMovement;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Client to server: lean direction. Sent on change only, never per tick.
 *
 * <p>The server stores it so a server-side rule can react to leaning (for
 * example refusing it while prone or in water). The camera roll itself is
 * local, because only the player leaning can see their own horizon tilt.
 */
public record LeanPayload(byte lean) implements CustomPayload {
    public static final CustomPayload.Id<LeanPayload> ID =
            new CustomPayload.Id<>(TacticalMovement.id("lean"));

    public static final PacketCodec<RegistryByteBuf, LeanPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, LeanPayload::lean, LeanPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
