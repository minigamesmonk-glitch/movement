package com.tacticalmovement;

import com.tacticalmovement.config.TacticalConfig;
import com.tacticalmovement.movement.TacticalStateManager;
import com.tacticalmovement.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entrypoint. Runs on both the client and a dedicated server.
 *
 * <p>Responsibilities: read the config, register the payload types and their
 * server-side handlers, re-assert the stance pose after vanilla has ticked the
 * player, and expose an operator command to reload the config.
 */
public final class TacticalMovement implements ModInitializer {
    public static final String MOD_ID = "tacticalmovement";
    public static final Logger LOGGER = LoggerFactory.getLogger("Tactical Movement");

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        TacticalConfig.load();
        ModNetworking.registerCommon();

        // Vanilla recomputes the player pose every tick. Re-asserting ours after
        // the server tick is cheaper and far less invasive than a mixin on
        // PlayerEntity#updatePose, and it keeps the synced pose authoritative.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            TacticalStateManager.tickCooldowns();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                TacticalStateManager.applyPose(player);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                TacticalStateManager.reset(handler.getPlayer().getUuid()));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("tactical")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("reload").executes(context -> {
                            TacticalConfig.load();
                            context.getSource().sendFeedback(
                                    () -> Text.literal("Tactical Movement: config reloaded."), true);
                            return 1;
                        }))));
    }
}
