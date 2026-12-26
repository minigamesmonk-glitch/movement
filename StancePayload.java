package com.tacticalmovement.network;

import com.tacticalmovement.TacticalMovement;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Client to server: the stance the player wants next. */
public record StancePayload(byte stance) implements CustomPayload {
    public static final CustomPayload.Id<StancePayload> ID =
            new CustomPayload.Id<>(TacticalMovement.id("stance"));

    public static final PacketCodec<RegistryByteBuf, StancePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BYTE, StancePayload::stance, StancePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
