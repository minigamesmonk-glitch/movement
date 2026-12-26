package com.tacticalmovement.movement;

/**
 * Lean direction.
 *
 * <p>Leaning is a first-person camera effect plus a small mobility cost. It
 * deliberately does not move the hitbox: a lean that shifted your collision box
 * would let a player peek through a wall they cannot see through, and it would
 * be trivially desynced from the server.
 */
public enum Lean {
    NONE,
    LEFT,
    RIGHT;

    public static Lean byId(byte id) {
        return switch (id) {
            case 1 -> LEFT;
            case 2 -> RIGHT;
            default -> NONE;
        };
    }

    public byte id() {
        return (byte) this.ordinal();
    }

    /** +1 for a left roll, -1 for a right roll, 0 for level. */
    public float sign() {
        return switch (this) {
            case LEFT -> 1.0f;
            case RIGHT -> -1.0f;
            case NONE -> 0.0f;
        };
    }
}
