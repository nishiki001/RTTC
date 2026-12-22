package io.github.nishiki001.rttc.content.bronze;

import net.minecraft.world.inventory.MenuType;
import io.github.nishiki001.rttc.hearth.HearthMenu;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CrucibleMenu extends HearthMenu {
    private static final int[][] INPUTS = {{62, 31}, {62, 49}};
    private final Level level;

    /** Client side. */
    public CrucibleMenu(MenuType<?> type, int containerId, Inventory inventory) {
        this(type, containerId, inventory, new SimpleContainer(CrucibleBlockEntity.SLOTS), new SimpleContainerData(CrucibleBlockEntity.DATA_COUNT));
    }

    public CrucibleMenu(MenuType<?> type, int containerId, Inventory inventory, Container crucible, ContainerData data) {
        super(type, containerId, inventory, crucible, data, INPUTS);
        this.level = inventory.player.level();
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return AlloyingRecipe.accepts(this.level, this.hearth, slot, stack);
    }
}
