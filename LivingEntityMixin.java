package com.tacticalmovement.mixin;

import com.tacticalmovement.config.TacticalConfig;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Purpose: stance speed.
 *
 * <p>Scaling the returned value instead of adding an attribute modifier means
 * nothing has to be added and removed as the player changes stance, and no
 * modifier leaks onto the player when the mod is removed. Vanilla's own sprint
 * and effect modifiers are still in the attribute, so they stack normally.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getMovementSpeed", at = @At("RETURN"), cancellable = true)
    private void tacticalmovement$stanceSpeed(CallbackInfoReturnable<Float> cir) {
        if (!(((Object) this) instanceof PlayerEntity player)) {
            return;
        }
        TacticalConfig config = TacticalConfig.get();
        if (!config.enableStances) {
            return;
        }

        EntityPose pose = player.getPose();
        double factor = 1.0;

        if (pose == EntityPose.CROUCHING) {
            factor = config.crouchSpeed;
        } else if (pose == EntityPose.SWIMMING && !player.isTouchingWater()) {
            factor = config.proneSpeed;
        }

        if (Math.abs(factor - 1.0) > 1.0E-6) {
            cir.setReturnValue((float) (cir.getReturnValue() * factor));
        }
    }
}
