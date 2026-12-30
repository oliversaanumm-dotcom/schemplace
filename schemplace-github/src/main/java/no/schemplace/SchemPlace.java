package no.schemplace;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.litematica.config.Configs;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.CrafterMenu;
import org.lwjgl.glfw.GLFW;

public class SchemPlace implements ClientModInitializer {
    public static boolean easyPlace = false;
    private int crafterId = -1;
    private int wait = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("schemplace", "keys"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Crafter AutoFill-meny", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Easy Place av/på", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));
        CrafterPattern.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new CrafterScreen());
            while (toggle.consumeClick()) {
                easyPlace = !easyPlace;
                // Litematicas egen Easy Place kan flytte items, så den holdes av
                if (easyPlace) Configs.Generic.EASY_PLACE_MODE.setBooleanValue(false);
                if (mc.player != null) mc.player.displayClientMessage(
                        Component.literal("Easy Place: " + (easyPlace ? "PÅ" : "AV")), true);
            }
            applyPattern(mc);
        });
    }

    /** Låser/åpner tomme crafter-ruter etter mønsteret. Flytter aldri items. */
    private void applyPattern(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null
                || !(mc.player.containerMenu instanceof CrafterMenu crafter)) {
            crafterId = -1;
            return;
        }
        if (crafter.containerId != crafterId) {
            crafterId = crafter.containerId;
            wait = 5; // vent på data fra serveren
        }
        if (wait <= 0 || --wait > 0 || !CrafterPattern.auto || mc.player.isSpectator()) return;

        for (int i = 0; i < 9; i++) {
            boolean enabled = CrafterPattern.enabled[i];
            if (crafter.getSlot(i).hasItem() || crafter.isSlotDisabled(i) != enabled) continue;
            crafter.setSlotState(i, enabled);
            mc.gameMode.handleSlotStateChanged(i, crafter.containerId, enabled);
        }
    }
}
