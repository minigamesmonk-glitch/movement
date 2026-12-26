package com.tacticalmovement.network;

import com.tacticalmovement.TacticalMovement;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/**
 * Client to server: "I want to vault".
 *
 * <p>Carries no coordinates on purpose. The server re-runs
 * {@code VaultFinder} from the player's real position and applies the impulse
 * itself, so a modified client cannot ask to be flung somewhere it is not
 * standing.
 */
public record VaultRequestPayload() implements CustomPayload {
    public static final VaultRequestPayload INSTANCE = new VaultRequestPayload();

    public static final CustomPayload.Id<VaultRequestPayload> ID =
            new CustomPayload.Id<>(TacticalMovement.id("vault_request"));

    public static final PacketCodec<RegistryByteBuf, VaultRequestPayload> CODEC =
            PacketCodec.unit(INSTANCE);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
