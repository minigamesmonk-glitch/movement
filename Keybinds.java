package com.tacticalmovement.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Four bindings, each on a key vanilla leaves empty: Z, X, V and Left Alt.
 *
 * <p>On 1.21.6 the category is still a plain translation key string;
 * KeyBinding.Category only arrives in 1.21.9. Every binding can be rebound in
 * the vanilla controls screen, and none of them share a default with a vanilla
 * action.
 */
public final class Keybinds {
    public static final String CATEGORY = "category.tacticalmovement";

    public static final KeyBinding LEAN_LEFT = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.tacticalmovement.lean_left",
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY));

    public static final KeyBinding LEAN_RIGHT = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.tacticalmovement.lean_right",
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY));

    public static final KeyBinding CYCLE_STANCE = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.tacticalmovement.cycle_stance",
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));

    public static final KeyBinding VAULT = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.tacticalmovement.vault",
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, CATEGORY));

    private Keybinds() {
    }

    /** Touching the class registers all four bindings. */
    public static void register() {
        // Static initialisation does the work; this method exists so the
        // client entrypoint reads as an explicit list of setup steps.
    }
}
