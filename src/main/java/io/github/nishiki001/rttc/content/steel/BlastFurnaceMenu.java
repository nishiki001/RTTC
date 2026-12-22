package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.hearth.HearthFuel;
import io.github.nishiki001.rttc.hearth.HearthMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;

public class BlastFurnaceMenu extends HearthMenu {
    private static final int[][] INPUTS = {{62, 40}};

    /** Client side. */
    public BlastFurnaceMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BlastFurnaceBlockEntity.SLOTS), new SimpleContainerData(BlastFurnaceBlockEntity.DATA_COUNT));
    }

    public BlastFurnaceMenu(int containerId, Inventory inventory, Container furnace, ContainerData data) {
        super(ModMenus.BLAST_FURNACE.get(), containerId, inventory, furnace, data, INPUTS);
    }

    @Override
    public HearthFuel fuelKind() {
        return HearthFuel.COKE;
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return stack.is(Tags.Items.INGOTS_IRON);
    }
}
