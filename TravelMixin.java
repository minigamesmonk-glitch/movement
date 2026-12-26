package com.tacticalmovement.mixin;

import com.tacticalmovement.client.MovementSmoother;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Purpose: acceleration, deceleration and air control.
 *
 * <p>LivingEntity#travel receives the movement input as a parameter, so this
 * swaps that one argument and leaves the rest of vanilla movement intact. It is
 * registered in the client mixin config because the local player's input only
 * exists on the client — a dedicated server never loads this class, so the
 * server keeps vanilla physics for validation.
 */
@Mixin(LivingEntity.class)
public abstract class TravelMixin {
    @ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true)
    private Vec3d tacticalmovement$smoothInput(Vec3d movementInput) {
        if (!(((Object) this) instanceof ClientPlayerEntity player)) {
            return movementInput;
        }
        return MovementSmoother.smooth(player, movementInput);
    }
}
