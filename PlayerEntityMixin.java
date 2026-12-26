package com.tacticalmovement.mixin;

import com.tacticalmovement.config.TacticalConfig;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Purpose: let the config set the crouch and prone hitbox.
 *
 * <p>There is no Fabric API for entity dimensions, and no vanilla way to make a
 * crouching player 1.4 tall or a prone player 0.6 tall. This is the smallest
 * possible hook: it only answers for CROUCHING and SWIMMING poses, returns the
 * vanilla value for everything else, and does nothing at all when stances are
 * disabled.
 *
 * <p>Because it is pose-driven rather than state-driven, it behaves identically
 * on the client and on a dedicated server, and a second player's client sizes
 * your hitbox from the pose it was sent.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void tacticalmovement$stanceDimensions(EntityPose pose,
                                                   CallbackInfoReturnable<EntityDimensions> cir) {
        TacticalConfig config = TacticalConfig.get();
        if (!config.enableStances) {
            return;
        }

        if (pose == EntityPose.CROUCHING) {
            cir.setReturnValue(EntityDimensions
                    .fixed(0.6f, (float) config.crouchHeight)
                    .withEyeHeight((float) config.crouchEyeHeight));
        } else if (pose == EntityPose.SWIMMING) {
            cir.setReturnValue(EntityDimensions
                    .fixed(0.6f, (float) config.proneHeight)
                    .withEyeHeight((float) config.proneEyeHeight));
        }
    }
}
