package com.tacticalmovement.client;

import com.tacticalmovement.config.TacticalConfig;
import com.tacticalmovement.movement.Lean;
import com.tacticalmovement.movement.Stance;
import com.tacticalmovement.movement.TacticalStateManager;
import com.tacticalmovement.network.LeanPayload;
import com.tacticalmovement.network.StancePayload;
import com.tacticalmovement.network.StanceSyncPayload;
import com.tacticalmovement.network.VaultRequestPayload;
import com.tacticalmovement.vault.VaultFinder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.util.HashSet;
import java.util.Set;

/**
 * Reads the keybinds once per client tick and sends intent to the server.
 *
 * <p>Nothing here moves the player. The only local effects are the smoothed
 * camera roll and a first-use hint, which are both presentation.
 */
public final class ClientController {
    private static final Set<String> SHOWN_HINTS = new HashSet<>();

    private static Lean sentLean = Lean.NONE;
    private static Lean activeLean = Lean.NONE;
    private static float leanProgress;
    private static boolean vaultHeld;

    private ClientController() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientController::tick);

        ClientPlayNetworking.registerGlobalReceiver(StanceSyncPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    ClientPlayerEntity player = context.client().player;
                    if (player != null) {
                        TacticalStateManager.get(player.getUuid()).setStance(Stance.byId(payload.stance()));
                    }
                }));
    }

    /** Current roll in degrees, read by the camera mixin. */
    public static float leanRollDegrees() {
        return leanProgress * (float) TacticalConfig.get().leanAngleDegrees;
    }

    /** Multiplier applied to ground speed while leaning. */
    public static double leanSpeedFactor() {
        TacticalConfig config = TacticalConfig.get();
        return activeLean == Lean.NONE ? 1.0 : config.leanSpeedPenalty;
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            reset();
            return;
        }
        TacticalConfig config = TacticalConfig.get();
        tickStance(player, config);
        tickLean(player, config);
        tickVault(client, player, config);
        enforcePose(player);
    }

    private static void tickStance(ClientPlayerEntity player, TacticalConfig config) {
        if (!config.enableStances) {
            return;
        }
        while (Keybinds.CYCLE_STANCE.wasPressed()) {
            // Cycle from the synced stance, never from the local pose: vanilla
            // rewrites the local pose every tick.
            Stance current = TacticalStateManager.get(player.getUuid()).stance();
            ClientPlayNetworking.send(new StancePayload(current.next(config.enableProne).id()));
            hint(player, "stance", "hint.tacticalmovement.stance");
        }
    }

    /**
     * Re-applies the synced stance as a pose after vanilla has ticked the local
     * player. The server does the same on its side; doing it here keeps the
     * camera and hitbox correct between the server's pose updates.
     */
    private static void enforcePose(ClientPlayerEntity player) {
        if (!TacticalConfig.get().enableStances || player.isTouchingWater()) {
            return;
        }
        EntityPose target = switch (TacticalStateManager.get(player.getUuid()).stance()) {
            case CROUCHED -> EntityPose.CROUCHING;
            case PRONE -> EntityPose.SWIMMING;
            case STANDING -> EntityPose.STANDING;
        };
        if (player.getPose() != target) {
            player.setPose(target);
        }
    }

    private static void tickLean(ClientPlayerEntity player, TacticalConfig config) {
        Lean target = Lean.NONE;
        if (config.enableLean && player.isOnGround()) {
            if (Keybinds.LEAN_LEFT.isPressed()) {
                target = Lean.LEFT;
            } else if (Keybinds.LEAN_RIGHT.isPressed()) {
                target = Lean.RIGHT;
            }
        }

        activeLean = target;
        if (target != sentLean) {
            ClientPlayNetworking.send(new LeanPayload(target.id()));
            sentLean = target;
            if (target != Lean.NONE) {
                hint(player, "lean", "hint.tacticalmovement.lean");
            }
        }

        double smoothing = MathHelper.clamp(config.leanSmoothing, 0.05, 1.0);
        leanProgress += (target.sign() - leanProgress) * (float) smoothing;
    }

    private static void tickVault(MinecraftClient client, ClientPlayerEntity player, TacticalConfig config) {
        if (!config.enableVault) {
            vaultHeld = false;
            return;
        }

        boolean pressed = Keybinds.VAULT.isPressed();
        boolean manual = pressed && !vaultHeld;
        vaultHeld = pressed;

        boolean contextual = client.options.jumpKey.wasPressed()
                && client.options.forwardKey.isPressed()
                && player.isOnGround();

        if (!manual && !contextual) {
            return;
        }
        if (player.isSpectator() || player.isGliding() || player.isTouchingWater()) {
            return;
        }
        // Cheap local pre-check so a failed vault never costs a round trip.
        if (VaultFinder.find(client.world, player) == null) {
            return;
        }

        ClientPlayNetworking.send(VaultRequestPayload.INSTANCE);
        hint(player, "vault", "hint.tacticalmovement.vault");
    }

    private static void hint(ClientPlayerEntity player, String key, String translationKey) {
        if (!TacticalConfig.get().enableHints || !SHOWN_HINTS.add(key)) {
            return;
        }
        player.sendMessage(Text.translatable(translationKey).formatted(Formatting.GRAY), true);
    }

    public static void reset() {
        activeLean = Lean.NONE;
        sentLean = Lean.NONE;
        leanProgress = 0.0f;
        vaultHeld = false;
        MovementSmoother.reset();
    }
}
