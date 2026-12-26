package com.tacticalmovement.movement;

import com.tacticalmovement.config.TacticalConfig;
import net.minecraft.entity.EntityPose;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Holds one {@link TacticalState} per player UUID and owns the single place
 * where the server turns that state into a vanilla pose.
 */
public final class TacticalStateManager {
    private static final Map<UUID, TacticalState> STATES = new ConcurrentHashMap<>();

    private TacticalStateManager() {
    }

    public static TacticalState get(UUID uuid) {
        return STATES.computeIfAbsent(uuid, key -> new TacticalState());
    }

    public static void reset(UUID uuid) {
        STATES.remove(uuid);
    }

    public static void tickCooldowns() {
        for (TacticalState state : STATES.values()) {
            state.tick();
        }
    }

    /** Applies the stored stance as a vanilla pose. Called every server tick. */
    public static void applyPose(ServerPlayerEntity player) {
        if (!TacticalConfig.get().enableStances) {
            return;
        }
        EntityPose target = switch (get(player.getUuid()).stance()) {
            case CROUCHED -> EntityPose.CROUCHING;
            case PRONE -> EntityPose.SWIMMING;
            case STANDING -> EntityPose.STANDING;
        };
        if (player.getPose() != target) {
            player.setPose(target);
        }
    }
}
