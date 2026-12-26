package com.tacticalmovement;

import com.tacticalmovement.client.ClientController;
import com.tacticalmovement.client.Keybinds;
import com.tacticalmovement.config.TacticalConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public final class TacticalMovementClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TacticalConfig.load();
        Keybinds.register();
        ClientController.register();

        // Local reload: the config file is the client's own, so an operator
        // permission is neither needed nor available here.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("tacticalreload").executes(context -> {
                    TacticalConfig.load();
                    context.getSource().sendFeedback(Text.literal("Tactical Movement: config reloaded."));
                    return 1;
                })));
    }
}
