package com.macrolunge;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MacroLungeMod implements ClientModInitializer {
    private static final int TARGET_SLOT = 1; // slot 2 (0'dan baslar)
    private static final int HOLD_TICKS = 2;  // slot 2'de kac tick kalsin

    private static KeyBinding swapKey;
    private static int previousSlot = -1;
    private static int ticksLeft = 0;

    @Override
    public void onInitializeClient() {
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.macro_lunge.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            var inv = client.player.getInventory();

            if (ticksLeft > 0) {
                ticksLeft--;
                if (ticksLeft == 0 && previousSlot >= 0) {
                    inv.setSelectedSlot(previousSlot);
                    previousSlot = -1;
                }
                return;
            }

            if (swapKey.wasPressed() && client.currentScreen == null) {
                int current = inv.getSelectedSlot();
                if (current == TARGET_SLOT) return;
                previousSlot = current;
                inv.setSelectedSlot(TARGET_SLOT);
                ticksLeft = HOLD_TICKS;
            }
        });
    }
}
