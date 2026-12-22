package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BlastFurnaceScreen extends HearthScreen<BlastFurnaceMenu> {
    public BlastFurnaceScreen(BlastFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, RTTC.id("textures/gui/blast_furnace.png"), BlastFurnaceBlockEntity.TICKS_PER_INGOT,
                Component.translatable("gui.rttc.blast_furnace.no_input"), true);
    }
}
