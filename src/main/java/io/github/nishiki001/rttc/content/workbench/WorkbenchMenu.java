package io.github.nishiki001.rttc.content.workbench;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WorkbenchMenu extends MachineMenu {
    /** The button that empties the grid and its memory. */
    public static final int CLEAR = 0;
    public static final int GRID_X = 30, GRID_Y = 17;
    /** Before the player's inventory: the grid, the preview and the memory. */
    public static final int OWN_SLOTS = 2 * PatternGrid.SIZE + 1;

    private final PatternGrid grid;
    private final ContainerData data;

    public WorkbenchMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new PatternGrid(), new SimpleContainer(1), new SimpleContainerData(WorkbenchBlockEntity.DATA_SIZE));
    }

    WorkbenchMenu(int containerId, Inventory inventory, PatternGrid grid, Container preview, ContainerData data) {
        super(ModMenus.WORKBENCH.get(), containerId);
        this.grid = grid;
        this.data = data;
        for (int i = 0; i < PatternGrid.SIZE; i++) {
            addSlot(new Slot(grid, i, GRID_X + i % PatternGrid.WIDTH * 18, GRID_Y + i / PatternGrid.WIDTH * 18));
        }
        addSlot(new ShownSlot(preview, 0, 124, 35, true));
        for (int i = 0; i < PatternGrid.SIZE; i++) {
            addSlot(new ShownSlot(grid.memory, i, 0, 0, false)); // only so that the client knows it
        }
        addPlayerSlots(inventory, 0, 8, 84);
        addDataSlots(data);
    }

    /** From 0 to 1. */
    public float progress() {
        return (float) this.data.get(WorkbenchBlockEntity.DATA_PROGRESS) / WorkbenchBlockEntity.WORK;
    }

    public WorkbenchBlockEntity.Status status() {
        return WorkbenchBlockEntity.Status.values()[this.data.get(WorkbenchBlockEntity.DATA_STATUS)];
    }

    /** What belongs in an empty slot, or nothing. */
    public ItemStack missing(int slot) {
        return this.grid.getItem(slot).isEmpty() ? this.grid.memory.getItem(slot) : ItemStack.EMPTY;
    }

    /** With an empty hand on an empty slot, it forgets what belongs there. */
    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot >= 0 && slot < PatternGrid.SIZE && type == ClickType.PICKUP && getCarried().isEmpty() && this.grid.getItem(slot).isEmpty()) {
            this.grid.forget(slot);
        } else {
            super.clicked(slot, button, type, player);
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != CLEAR) {
            return false;
        }
        for (int i = 0; i < PatternGrid.SIZE; i++) {
            quickMoveStack(player, i);
            this.grid.forget(i);
        }
        return true;
    }

    /** Only what belongs into the grid goes there. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (index < OWN_SLOTS || !this.grid.remembers(slot.getItem())) {
            return super.quickMoveStack(player, index);
        }
        ItemStack rest = this.grid.fill(slot.getItem(), false);
        if (rest.getCount() == slot.getItem().getCount()) {
            return super.quickMoveStack(player, index);
        }
        slot.setByPlayer(rest);
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.grid.stillValid(player);
    }

    /** Can't be touched. */
    private static final class ShownSlot extends Slot {
        private final boolean active;

        ShownSlot(Container container, int slot, int x, int y, boolean active) {
            super(container, slot, x, y);
            this.active = active;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean isActive() {
            return this.active;
        }
    }
}
