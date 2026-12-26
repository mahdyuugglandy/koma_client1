package com.koma.client.util;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Safe LWJGL keyboard and mouse state helper for remapped MC 1.8.9 keybinds.
 */
public final class KeybindUtil {
    private KeybindUtil() {}

    public static boolean isKeyBindDown(KeyBinding binding) {
        if (binding == null) return false;
        int code = binding.getKeyCode();
        if (code == 0) return false;
        if (code < 0) {
            int button = code + 100;
            return button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
        }
        return code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
    }

    public static String getKeyDisplayName(int keyCode) {
        if (keyCode == 0 || keyCode == Keyboard.KEY_NONE) {
            return "NONE";
        }
        if (keyCode < 0) {
            return "M" + (keyCode + 101);
        }
        String name = Keyboard.getKeyName(keyCode);
        return name != null ? name : ("KEY_" + keyCode);
    }
}
