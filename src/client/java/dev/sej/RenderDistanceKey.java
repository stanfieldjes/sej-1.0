package dev.sej;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Render distance (shown to players as "Fog Distance", see ItemNames).
 *
 * Beta-style key: F steps to the next shorter distance (wrapping round from the shortest
 * to the longest). Holding the sneak key (whatever it's bound to) while pressing F goes longer instead.
 *
 * Render distance is also locked to {@link #STEPS}: anything else that sets it (Sodium's
 * settings, another mod, an edited options.txt) is snapped to the nearest stop.
 *
 * Call {@link #register()} from the client initializer.
 */
public final class RenderDistanceKey {

    /** Render distance at each stop, in chunks. Shared with the Video screen's Fog Distance button. */
    public static final int[] STEPS = {2, 4, 8, 12, 16};

    /** Nostalgic Tweaks' key that does the same job; unbound if it's on the same key as ours. */
    private static final String NT_TOGGLE_FOG = "key.nostalgic_tweaks.toggle_fog";

    // Vanilla's "Render Distance" text, which ItemNames renames to "Fog Distance".
    public static final KeyBinding KEY = new KeyBinding("options.renderDistance",
            InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, KeyBinding.MISC_CATEGORY);

    private static boolean checkedNostalgicTweaks;

    private RenderDistanceKey() {}

    public static void register() {
        KeyBindingHelper.registerKeyBinding(KEY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!checkedNostalgicTweaks) {
                checkedNostalgicTweaks = true;
                unbindNostalgicTweaks(client.options);
            }
            lockToSteps(client.options);
            while (KEY.wasPressed()) {
                step(client, !isHeld(client, client.options.sneakKey));
            }
        });
    }

    /** Snaps render distance to the nearest stop if something set it in between. */
    private static void lockToSteps(GameOptions options) {
        int current = options.getViewDistance().getValue();
        int locked = STEPS[nearestStep(current)];
        if (locked == current) return;
        options.getViewDistance().setValue(locked);
        options.write();
    }

    /** Moves one stop shorter or longer, wrapping round at the ends. */
    private static void step(MinecraftClient client, boolean shorter) {
        int current = client.options.getViewDistance().getValue();
        int next = shorter ? nextShorter(current) : nextLonger(current);

        client.options.getViewDistance().setValue(next); // vanilla reloads the terrain on change
        client.options.write();
    }

    /**
     * Whether the key or mouse button bound to this is physically held. Not KeyBinding.isPressed(),
     * which stays on while Toggle Sneak is on even after the key is let go.
     */
    private static boolean isHeld(MinecraftClient client, KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        long window = client.getWindow().getHandle();
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
        }
        return key.getCode() != InputUtil.UNKNOWN_KEY.getCode() && InputUtil.isKeyPressed(window, key.getCode());
    }

    /** Largest stop below the current distance, or the longest stop if there's none. */
    private static int nextShorter(int current) {
        for (int i = STEPS.length - 1; i >= 0; i--) {
            if (STEPS[i] < current) return STEPS[i];
        }
        return STEPS[STEPS.length - 1];
    }

    /** Smallest stop above the current distance, or the shortest stop if there's none. */
    private static int nextLonger(int current) {
        for (int step : STEPS) {
            if (step > current) return step;
        }
        return STEPS[0];
    }

    /** Index of the stop closest to this distance. */
    public static int nearestStep(int chunks) {
        int best = 0;
        for (int i = 1; i < STEPS.length; i++) {
            if (Math.abs(STEPS[i] - chunks) < Math.abs(STEPS[best] - chunks)) best = i;
        }
        return best;
    }

    /**
     * Both keys firing would step twice per press, so Nostalgic Tweaks' key is unbound when it
     * clashes with ours. Only checked once per launch: rebinding it to another key later sticks.
     */
    private static void unbindNostalgicTweaks(GameOptions options) {
        for (KeyBinding binding : options.allKeys) {
            if (binding.getTranslationKey().equals(NT_TOGGLE_FOG) && !binding.isUnbound() && binding.equals(KEY)) {
                options.setKeyCode(binding, InputUtil.UNKNOWN_KEY);
                KeyBinding.updateKeysByCode();
                options.write();
                return;
            }
        }
    }
}