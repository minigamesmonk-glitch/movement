package com.tacticalmovement.movement;

/** Per-player state that is not already covered by a vanilla synced field. */
public final class TacticalState {
    private Stance stance = Stance.STANDING;
    private Lean lean = Lean.NONE;
    private int vaultCooldown;

    public Stance stance() {
        return stance;
    }

    public void setStance(Stance stance) {
        this.stance = stance;
    }

    public Lean lean() {
        return lean;
    }

    public void setLean(Lean lean) {
        this.lean = lean;
    }

    public int vaultCooldown() {
        return vaultCooldown;
    }

    public void setVaultCooldown(int ticks) {
        this.vaultCooldown = Math.max(0, ticks);
    }

    public void tick() {
        if (vaultCooldown > 0) {
            vaultCooldown--;
        }
    }
}
