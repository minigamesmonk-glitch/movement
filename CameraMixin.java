package com.tacticalmovement.mixin;

import com.tacticalmovement.client.ClientController;
import net.minecraft.client.render.Camera;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Purpose: lean.
 *
 * <p>Minecraft's camera has no roll channel, so the only way to tilt the horizon
 * is to post-multiply the camera quaternion by a rotation about its own forward
 * axis. One hook, return value only, and it returns the untouched quaternion
 * whenever the roll is zero — which is almost always.
 *
 * <p>Because it edits the camera rather than the world, it composes with shader
 * packs and with other camera mods that also write to the rotation.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "getRotation", at = @At("RETURN"), cancellable = true)
    private void tacticalmovement$leanRoll(CallbackInfoReturnable<Quaternionf> cir) {
        float degrees = ClientController.leanRollDegrees();
        if (Math.abs(degrees) < 0.01f) {
            return;
        }
        Quaternionf rolled = new Quaternionf(cir.getReturnValue());
        rolled.rotateZ((float) Math.toRadians(degrees));
        cir.setReturnValue(rolled);
    }
}
