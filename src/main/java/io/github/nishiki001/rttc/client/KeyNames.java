package io.github.nishiki001.rttc.client;

import net.minecraft.network.chat.Component;

/** The keys that our texts speak of, as the player has set them, in the order of their placeholders: %1$s to %4$s. */
public final class KeyNames {
    private static final Object[] ALL = {Component.keybind("key.jump"), Component.keybind("key.sprint"), Component.keybind("key.rttc.night_vision"), Component.keybind("key.rttc.manual")};

    private KeyNames() {}

    public static Component translate(String key) {
        return Component.translatable(key, ALL);
    }
}
