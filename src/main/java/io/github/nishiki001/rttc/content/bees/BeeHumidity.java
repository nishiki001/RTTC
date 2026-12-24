package io.github.nishiki001.rttc.content.bees;

import net.minecraft.network.chat.Component;

/** How damp the air is. Only a grand apiary can set it, and it only makes bees faster. */
public enum BeeHumidity {
    DRY, FRESH, DAMP;

    public Component title() {
        return Component.translatable("bees.rttc.humidity." + ordinal());
    }
}
