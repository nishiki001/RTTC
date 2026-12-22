package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Vanilla's ChestMenu, but as wide and as high as the metal says. */
public class MetalChestMenu extends AbstractContainerMenu {
    public static final int SLOT = 18;

    public final ChestMetal metal;
    private final Container container;

    /** On the client. */
    public MetalChestMenu(ChestMetal metal, int containerId, Inventory inventory) {
        this(metal, containerId, inventory, new SimpleContainer(metal.size()));
    }

    MetalChestMenu(ChestMetal metal, int containerId, Inventory inventory, Container container) {
        super(ModMenus.METAL_CHESTS.get(metal).get(), containerId);
        checkContainerSize(container, metal.size());
        this.metal = metal;
        this.container = container;
        container.startOpen(inventory.player);
        addSlots(container, 0, 8, 18, metal.columns, metal.rows);
        int x = 8 + (metal.columns - 9) * SLOT / 2, y = 31 + metal.rows * SLOT;
        addSlots(inventory, 9, x, y, 9, 3);
        addSlots(inventory, 0, x, y + 58, 9, 1);
    }

    private void addSlots(Container from, int first, int x, int y, int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                addSlot(new Slot(from, first + row * columns + column, x + column * SLOT, y + row * SLOT));
            }
        }
    }

    Container container() {
        return this.container;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem(), before = stack.copy();
        int size = this.metal.size();
        if (!(index < size ? moveItemStackTo(stack, size, this.slots.size(), true) : moveItemStackTo(stack, 0, size, false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
