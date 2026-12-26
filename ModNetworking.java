package com.tacticalmovement.network;

import com.tacticalmovement.config.TacticalConfig;
import com.tacticalmovement.movement.Lean;
import com.tacticalmovement.movement.Stance;
import com.tacticalmovement.movement.TacticalState;
import com.tacticalmovement.movement.TacticalStateManager;
import com.tacticalmovement.vault.VaultFinder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityPose;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Payload registration and the server half of every movement request.
 *
 * <p>Rules applied here, all of them cheap enough to run on every packet:
 * the feature must be enabled, the player must be in a state where the action
 * makes sense, the world must actually allow it, and any cooldown must be clear.
 * Anything that fails is dropped silently — the client's next tick reads the
 * authoritative pose back and corrects itself, so there is no desync to repair.
 */
public final class ModNetworking {
    private ModNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.playC2S().register(StancePayload.ID, StancePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LeanPayload.ID, LeanPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VaultRequestPayload.ID, VaultRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StanceSyncPayload.ID, StanceSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(StancePayload.ID, (payload, context) -> {
            MinecraftServer server = context.player().getServer();
            if (server != null) {
                server.execute(() -> onStance(context.player(), payload));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(LeanPayload.ID, (payload, context) -> {
            MinecraftServer server = context.player().getServer();
            if (server != null) {
                server.execute(() -> onLean(context.player(), payload));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(VaultRequestPayload.ID, (payload, context) -> {
            MinecraftServer server = context.player().getServer();
            if (server != null) {
                server.execute(() -> onVault(context.player()));
            }
        });
    }

    private static void onStance(ServerPlayerEntity player, StancePayload payload) {
        TacticalConfig config = TacticalConfig.get();
        Stance requested = Stance.byId(payload.stance());
        TacticalState state = TacticalStateManager.get(player.getUuid());

        // Prone needs the feature on; standing up is the only transition that can
        // put a player inside a block, so it needs the real collision check.
        boolean allowed = config.enableStances
                && (requested != Stance.PRONE || config.enableProne)
                && (requested != Stance.STANDING || hasRoomToStand(player));

        if (allowed) {
            state.setStance(requested);
            TacticalStateManager.applyPose(player);
        }

        // Always answer. A rejection snaps the client back to the stance it
        // actually has, instead of leaving it a tick ahead of the server.
        ServerPlayNetworking.send(player, new StanceSyncPayload(state.stance().id()));
    }

    private static void onLean(ServerPlayerEntity player, LeanPayload payload) {
        TacticalConfig config = TacticalConfig.get();
        TacticalState state = TacticalStateManager.get(player.getUuid());

        if (!config.enableLean) {
            state.setLean(Lean.NONE);
            return;
        }
        boolean blocked = player.isTouchingWater() || player.isGliding() || player.isSpectator();
        state.setLean(blocked ? Lean.NONE : Lean.byId(payload.lean()));
    }

    private static void onVault(ServerPlayerEntity player) {
        TacticalConfig config = TacticalConfig.get();
        if (!config.enableVault) {
            return;
        }
        if (player.isSpectator() || player.isGliding() || player.isTouchingWater()) {
            return;
        }
        if (player.getAbilities().flying) {
            return;
        }

        TacticalState state = TacticalStateManager.get(player.getUuid());
        if (state.vaultCooldown() > 0) {
            return;
        }

        VaultFinder.Ledge ledge = VaultFinder.find(player.getWorld(), player);
        if (ledge == null) {
            return;
        }

        Vec3d look = Vec3d.fromPolar(0.0f, player.getYaw());
        Vec3d direction = new Vec3d(look.x, 0.0, look.z).normalize();

        // Enough vertical speed to clear the lip, from v = sqrt(2 * g * h).
        double lift = Math.sqrt(2.0 * 0.08 * (ledge.height() + 0.10));

        player.setVelocity(direction.x * config.vaultImpulse, lift, direction.z * config.vaultImpulse);
        player.velocityModified = true;
        player.fallDistance = 0.0f;
        state.setVaultCooldown(config.vaultCooldownTicks);
    }

    private static boolean hasRoomToStand(ServerPlayerEntity player) {
        Box box = player.getDimensions(EntityPose.STANDING).getBoxAt(player.getPos());
        return player.getWorld().isSpaceEmpty(player, box);
    }
}
