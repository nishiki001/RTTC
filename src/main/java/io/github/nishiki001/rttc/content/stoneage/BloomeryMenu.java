package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.hearth.HearthMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class BloomeryMenu extends HearthMenu {
    private static final int[][] INPUTS = {{62, 40}};

    /** Client side. */
    public BloomeryMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BloomeryBlockEntity.SLOTS), new SimpleContainerData(BloomeryBlockEntity.DATA_COUNT));
    }

    BloomeryMenu(int containerId, Inventory inventory, Container bloomery, ContainerData data) {
        super(ModMenus.BLOOMERY.get(), containerId, inventory, bloomery, data, INPUTS);
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return stack.is(ModTags.BLOOMERY_ORES);
    }
}
