package com.tacticalmovement.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.tacticalmovement.TacticalMovement;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Every tunable value lives here, in config/tacticalmovement.json.
 *
 * <p>The defaults are tuned for casual skirmishes in buildings and corridors:
 * modest lean angles, a short vault reach, and stance speeds that stay usable
 * rather than punishing.
 *
 * <p>Both sides read this object. The client owns its file; the server owns its
 * own, and only the server's values gate what it will accept over the network.
 */
public final class TacticalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "tacticalmovement.json";

    private static TacticalConfig instance = new TacticalConfig();

    // --- feature toggles ---------------------------------------------------
    public boolean enableLean = true;
    public boolean enableStances = true;
    public boolean enableProne = true;
    public boolean enableVault = true;
    public boolean enableWeightedMovement = true;
    public boolean enableHints = true;

    // --- stance speeds, as multipliers on the vanilla speed attribute ------
    public double crouchSpeed = 0.60;
    public double proneSpeed = 0.28;

    // --- leaning -----------------------------------------------------------
    public double leanAngleDegrees = 10.0;
    public double leanSpeedPenalty = 0.90;
    public double leanSmoothing = 0.25;

    // --- weighted movement: 1.0 is vanilla's instant response --------------
    public double groundAcceleration = 0.45;
    public double groundDeceleration = 0.60;
    public double airControl = 0.18;

    // --- vaulting ----------------------------------------------------------
    public double vaultMinHeight = 0.5;
    public double vaultMaxHeight = 1.25;
    public double vaultReach = 1.4;
    public double vaultImpulse = 0.30;
    public int vaultCooldownTicks = 12;

    // --- stance geometry, in metres ---------------------------------------
    public double crouchHeight = 1.40;
    public double crouchEyeHeight = 1.20;
    public double proneHeight = 0.60;
    public double proneEyeHeight = 0.40;

    public TacticalConfig() {
        // Public no-arg constructor: Gson needs to instantiate the class.
    }

    public static TacticalConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        try {
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    TacticalConfig parsed = GSON.fromJson(reader, TacticalConfig.class);
                    if (parsed != null) {
                        instance = parsed;
                    }
                }
            }
            // Write back so a fresh install gets a complete, commented-by-shape file.
            instance.save();
        } catch (IOException | JsonParseException e) {
            TacticalMovement.LOGGER.warn("Could not read {}, keeping current values", FILE_NAME, e);
        }
    }

    public void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            TacticalMovement.LOGGER.warn("Could not write {}", FILE_NAME, e);
        }
    }
}
