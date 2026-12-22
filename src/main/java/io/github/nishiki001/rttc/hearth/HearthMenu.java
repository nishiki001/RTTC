package io.github.nishiki001.rttc.hearth;

import io.github.nishiki001.rttc.content.stoneage.FireStarterItem;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slots: inputs, fuel, output, then the player's inventory. Button {@link #IGNITE} is the flame icon. */
public abstract class HearthMenu extends AbstractContainerMenu {
    public static final int IGNITE = 0;
    protected final Container hearth;
    private final ContainerData data;
    private final int inputs;

    /** inputs are the x and y of every input slot. On the client, hearth and data are simple stand-ins. */
    protected HearthMenu(MenuType<?> type, int containerId, Inventory inventory, Container hearth, ContainerData data, int[][] inputs) {
        super(type, containerId);
        this.hearth = hearth;
        this.data = data;
        this.inputs = inputs.length;
        for (int i = 0; i < inputs.length; i++) {
            addSlot(new FilteredSlot(i, inputs[i][0], inputs[i][1]));
        }
        addSlot(new FilteredSlot(this.inputs, 24, 90));
        addSlot(new FilteredSlot(this.inputs + 1, 152, 40));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, 9 + row * 9 + column, 20 + column * 18, 126 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 20 + column * 18, 184));
        }
        addDataSlots(data);
    }

    /** The same rule as {@link HearthBlockEntity#acceptsInput}, but on both sides. */
    protected abstract boolean acceptsInput(int slot, ItemStack stack);

    public HearthFuel fuelKind() {
        return HearthFuel.CHARCOAL;
    }

    public int fuel() {
        return this.data.get(HearthBlockEntity.DATA_FUEL);
    }

    public int progress() {
        return this.data.get(HearthBlockEntity.DATA_PROGRESS);
    }

    public int heat() {
        return this.data.get(HearthBlockEntity.DATA_HEAT);
    }

    /** Whether there is steam to blow into the charcoal. */
    public boolean steam() {
        return this.data.get(HearthBlockEntity.DATA_STEAM) != 0;
    }

    public HearthBlockEntity.Problem problem() {
        return HearthBlockEntity.Problem.values()[this.data.get(HearthBlockEntity.DATA_PROBLEM)];
    }

    public boolean lit() {
        return problem() == HearthBlockEntity.Problem.ALREADY_LIT;
    }

    /** The flame icon was clicked: try the fire starter or flint and steel on the cursor. Nothing wears down if it can't burn. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack lighter = getCarried();
        if (id != IGNITE || !FireStarterItem.isLighter(lighter) || !(player.level() instanceof ServerLevel level)
                || !(this.hearth instanceof HearthBlockEntity be)) {
            return false;
        }
        if (!be.isFormed()) { // a wall was broken while the screen was open
            player.closeContainer();
            MultiblockFeedback.show(level, player, ((HearthBlock) be.getBlockState().getBlock()).multiblock(), be.getBlockPos(),
                    be.getBlockState().getValue(HearthBlock.FACING));
            return false;
        }
        if (!be.canLight()) {
            return false;
        }
        boolean lights = FireStarterItem.strike(level, be.getBlockPos().getCenter(), lighter, player,
                item -> level.playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS));
        if (lights) {
            be.setLit(true);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        int playerStart = this.inputs + 2, playerEnd = playerStart + 36;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < playerStart) {
            moved = moveItemStackTo(stack, playerStart, playerEnd, true);
        } else if (moveItemStackTo(stack, 0, this.inputs + 1, false)) { // not the output: merging ignores mayPlace
            moved = true;
        } else if (index < playerEnd - 9) {
            moved = moveItemStackTo(stack, playerEnd - 9, playerEnd, false);
        } else {
            moved = moveItemStackTo(stack, playerStart, playerEnd - 9, false);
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

    @Override
    public boolean stillValid(Player player) {
        return this.hearth.stillValid(player);
    }

    private class FilteredSlot extends Slot {
        FilteredSlot(int index, int x, int y) {
            super(HearthMenu.this.hearth, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            int slot = getContainerSlot();
            return slot < HearthMenu.this.inputs ? acceptsInput(slot, stack) : slot == HearthMenu.this.inputs && stack.is(fuelKind().tag);
        }
    }
}
