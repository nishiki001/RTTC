package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BloomeryScreen extends HearthScreen<BloomeryMenu> {
    public BloomeryScreen(BloomeryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, RTTC.id("textures/gui/bloomery.png"), BloomeryBlockEntity.TICKS_PER_ORE,
                Component.translatable("gui.rttc.bloomery.no_input"));
    }
}
