package com.bowboost.input;

import com.bowboost.BowBoostClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class KeybindManager {
    private static KeyMapping activate;
    private static boolean latched;

    private KeybindManager() {}

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(BowBoostClient.MOD_ID, "main"));
        activate = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.bowboost.activate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
    }

    /** True once per physical press. Holding the key down does not repeat. */
    public static boolean pressed() {
        boolean clicked = false;
        while (activate.consumeClick()) clicked = true;
        boolean result = clicked && !latched;
        latched = activate.isDown();
        return result;
    }

    public static Component keyName() {
        return activate.getTranslatedKeyMessage();
    }

    public static void rebind(InputConstants.Key key) {
        activate.setKey(key);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }
}
