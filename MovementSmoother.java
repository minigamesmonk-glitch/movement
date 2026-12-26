package com.tacticalmovement.client;

import com.tacticalmovement.config.TacticalConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Smooths the per-tick movement input vector.
 *
 * <p>The input is in the player's local frame (x = strafe, z = forward), so
 * easing it here keeps the feel independent of which way you are looking: a
 * direction change curves instead of snapping, and turning while sprinting
 * carries momentum. Airborne input is eased separately, which is the air-control
 * value.
 *
 * <p>Only the input is touched, never the position, so vanilla collision,
 * friction, ladders, water and knockback all still run exactly as before.
 */
public final class MovementSmoother {
    private static Vec3d smoothed = Vec3d.ZERO;

    private MovementSmoother() {
    }

    public static Vec3d smooth(ClientPlayerEntity player, Vec3d target) {
        TacticalConfig config = TacticalConfig.get();
        if (!config.enableWeightedMovement) {
            smoothed = target;
            return target;
        }

        boolean speedingUp = target.lengthSquared() > smoothed.lengthSquared();
        double rate = player.isOnGround()
                ? (speedingUp ? config.groundAcceleration : config.groundDeceleration)
                : config.airControl;

        double factor = MathHelper.clamp(rate, 0.0, 1.0);

        smoothed = new Vec3d(
                MathHelper.lerp(factor, smoothed.x, target.x),
                target.y,
                MathHelper.lerp(factor, smoothed.z, target.z));

        if (smoothed.lengthSquared() < 1.0E-5) {
            smoothed = Vec3d.ZERO;
        }
        return smoothed;
    }

    public static void reset() {
        smoothed = Vec3d.ZERO;
    }
}
