package com.macrolunge;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class MacroLungeMod implements ClientModInitializer {
    private static final int TARGET_SLOT = 1;   // slot 2 (0'dan baslar)
    private static final int ATTACK_DELAY = 1;  // slota gectikten kac tick sonra vursun
    private static final int RETURN_DELAY = 3;  // kac tick sonra eski slota donsun (max 5)

    private static KeyBinding swapKey;
    private static int previousSlot = -1;
    private static int ticks = -1; // -1 = bosta, 0+ = makro calisiyor

    @Override
    public void onInitializeClient() {
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.macro_lunge.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.interactionManager == null) {
                ticks = -1;
                return;
            }
            var inv = client.player.getInventory();
            boolean pressed = swapKey.wasPressed();

            if (ticks >= 0) {
                ticks++;
                if (ticks == ATTACK_DELAY) {
                    attack(client);
                }
                if (ticks >= RETURN_DELAY) {
                    inv.setSelectedSlot(previousSlot);
                    ticks = -1;
                    previousSlot = -1;
                }
                return;
            }

            if (pressed && client.currentScreen == null) {
                int current = inv.getSelectedSlot();
                if (current == TARGET_SLOT) return;
                previousSlot = current;
                inv.setSelectedSlot(TARGET_SLOT);
                ticks = 0;
            }
        });
    }

    private static void attack(MinecraftClient client) {
        if (client.crosshairTarget instanceof EntityHitResult hit) {
            client.interactionManager.attackEntity(client.player, hit.getEntity());
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
