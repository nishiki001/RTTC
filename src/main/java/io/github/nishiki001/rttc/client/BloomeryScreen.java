package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BloomeryScreen extends HearthScreen<BloomeryMenu> {
    public BloomeryScreen(BloomeryMenu menu, Inventory inventory, Component title) {
        this(menu, inventory, title, "bloomery", false);
    }

    public static BloomeryScreen steam(BloomeryMenu menu, Inventory inventory, Component title) {
        return new BloomeryScreen(menu, inventory, title, "steam_bloomery", true);
    }

    private BloomeryScreen(BloomeryMenu menu, Inventory inventory, Component title, String texture, boolean steam) {
        super(menu, inventory, title, RTTC.id("textures/gui/" + texture + ".png"), BloomeryBlockEntity.TICKS_PER_ORE,
                Component.translatable("gui.rttc.bloomery.no_input"), steam);
    }
}
