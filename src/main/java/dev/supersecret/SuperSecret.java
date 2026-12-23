package dev.supersecret;

import com.mojang.blaze3d.platform.InputConstants;
import dev.supersecret.mixin.GameRendererAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SuperSecret implements ClientModInitializer {
    private static final String[] EFFECTS = {
        "antialias", "art", "bits", "blobs", "blobs2", "blur", "bumpy", "color_convolve",
        "creeper", "deconverge", "desaturate", "flip", "fxaa", "green", "invert", "notch",
        "ntsc", "outline", "pencil", "phosphor", "scan_pincushion", "sobel", "spider", "wobble"
    };

    // -1 means off
    private int index = -1;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("supersecret", "main"));
        KeyMapping next = key("next", GLFW.GLFW_KEY_RIGHT_BRACKET, category);
        KeyMapping previous = key("previous", GLFW.GLFW_KEY_LEFT_BRACKET, category);
        KeyMapping off = key("off", GLFW.GLFW_KEY_BACKSLASH, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (next.consumeClick()) select(client, index + 1 >= EFFECTS.length ? -1 : index + 1);
            while (previous.consumeClick()) select(client, index < 0 ? EFFECTS.length - 1 : index - 1);
            while (off.consumeClick()) select(client, -1);
            // The game resets effects on perspective or world changes, so apply again each tick.
            if (index >= 0 && client.player != null) apply(client);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.supersecret." + name, InputConstants.Type.KEYSYM, code, category));
    }

    private void select(Minecraft client, int newIndex) {
        index = newIndex;
        if (index < 0) ((GameRendererAccessor) client.gameRenderer).supersecret$clear();
        else apply(client);
        if (client.player != null) {
            client.player.sendOverlayMessage(Component.literal(
                "Effect: " + (index < 0 ? "off" : EFFECTS[index])));
        }
    }

    private void apply(Minecraft client) {
        ((GameRendererAccessor) client.gameRenderer)
            .supersecret$set(Identifier.withDefaultNamespace(EFFECTS[index]));
    }
}
