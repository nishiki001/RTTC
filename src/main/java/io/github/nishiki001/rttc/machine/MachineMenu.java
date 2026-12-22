package io.github.nishiki001.rttc.machine;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The machine's slots, those that take items first, then the player's inventory. */
public abstract class MachineMenu extends AbstractContainerMenu {
    private int inputs, own;

    protected MachineMenu(MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    /** After the machine's own slots. inputs is how many of them shift-clicking fills; x and y are those of the first slot. */
    protected final void addPlayerSlots(Inventory inventory, int inputs, int x, int y) {
        this.inputs = inputs;
        this.own = this.slots.size();
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, 9 + row * 9 + column, x + column * 18, y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, x + column * 18, y + 58));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        int end = this.own + 36;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < this.own) {
            moved = moveItemStackTo(stack, this.own, end, true);
        } else if (moveItemStackTo(stack, 0, this.inputs, false)) { // not the output: merging ignores mayPlace
            moved = true;
        } else if (index < end - 9) {
            moved = moveItemStackTo(stack, end - 9, end, false);
        } else {
            moved = moveItemStackTo(stack, this.own, end - 9, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return before;
    }
}
