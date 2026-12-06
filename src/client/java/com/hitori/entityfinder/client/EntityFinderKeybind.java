
package com.hitori.entityfinder.client;

import com.hitori.entityfinder.EntityFinder;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class EntityFinderKeybind {

    public static KeyBinding OPEN_GUI;
    public static KeyBinding TOGGLE_FINDER;

    public static void register() {

        KeyBinding.Category category =
                KeyBinding.Category.create(EntityFinder.id("main"));

        OPEN_GUI = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.entityfinder.open_gui",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_R,
                        category
                )
        );

        TOGGLE_FINDER = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.entityfinder.toggle",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        category
                )
        );
    }
}
