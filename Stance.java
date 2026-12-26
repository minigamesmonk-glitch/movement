package com.tacticalmovement.movement;

import net.minecraft.entity.EntityPose;

/**
 * The stance a player is in.
 *
 * <p>Each stance maps to a vanilla pose rather than a custom one: crouch uses
 * CROUCHING and prone uses SWIMMING. Vanilla already syncs poses to every
 * tracking client and already sizes the hitbox for them, so the hitbox a
 * second player sees is correct without any custom packet.
 */
public enum Stance {
    STANDING,
    CROUCHED,
    PRONE;

    public static Stance byId(byte id) {
        return switch (id) {
            case 1 -> CROUCHED;
            case 2 -> PRONE;
            default -> STANDING;
        };
    }

    public static Stance fromPose(EntityPose pose) {
        if (pose == EntityPose.CROUCHING) {
            return CROUCHED;
        }
        if (pose == EntityPose.SWIMMING) {
            return PRONE;
        }
        return STANDING;
    }

    public byte id() {
        return (byte) this.ordinal();
    }

    /** Cycles standing -> crouched -> prone -> standing. */
    public Stance next(boolean proneAllowed) {
        return switch (this) {
            case STANDING -> CROUCHED;
            case CROUCHED -> proneAllowed ? PRONE : STANDING;
            case PRONE -> STANDING;
        };
    }
}
