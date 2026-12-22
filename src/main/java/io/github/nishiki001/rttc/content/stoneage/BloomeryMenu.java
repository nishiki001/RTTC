package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.registry.ModMenus;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slots: ore, charcoal, iron, then the player's inventory. Button {@link #IGNITE} is the flame icon. */
public class BloomeryMenu extends AbstractContainerMenu {
    public static final int IGNITE = 0;
    private static final int PLAYER_START = BloomeryBlockEntity.SLOTS;
    private static final int PLAYER_END = PLAYER_START + 36;
    private final Container bloomery;
    private final ContainerData data;

    /** Client side. */
    public BloomeryMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BloomeryBlockEntity.SLOTS), new SimpleContainerData(BloomeryBlockEntity.DATA_COUNT));
    }

    public BloomeryMenu(int containerId, Inventory inventory, Container bloomery, ContainerData data) {
        super(ModMenus.BLOOMERY.get(), containerId);
        this.bloomery = bloomery;
        this.data = data;
        addSlot(new FilteredSlot(BloomeryBlockEntity.ORE, 62, 40));
        addSlot(new FilteredSlot(BloomeryBlockEntity.FUEL, 24, 90));
        addSlot(new FilteredSlot(BloomeryBlockEntity.OUTPUT, 152, 40));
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

    public int fuel() {
        return this.data.get(BloomeryBlockEntity.DATA_FUEL);
    }

    public int progress() {
        return this.data.get(BloomeryBlockEntity.DATA_PROGRESS);
    }

    public boolean lit() {
        return this.data.get(BloomeryBlockEntity.DATA_LIT) != 0;
    }

    /** See {@link BloomeryBlockEntity#problem}. */
    @Nullable
    public String problem() {
        return BloomeryBlockEntity.problem(this.bloomery.getItem(BloomeryBlockEntity.ORE), fuel(),
                this.bloomery.getItem(BloomeryBlockEntity.OUTPUT), lit());
    }

    /** The flame icon was clicked: try the fire starter or flint and steel on the cursor. Nothing wears down if it can't burn. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack lighter = getCarried();
        if (id != IGNITE || !FireStarterItem.isLighter(lighter) || !(player.level() instanceof ServerLevel level)
                || !(this.bloomery instanceof BloomeryBlockEntity be)) {
            return false;
        }
        if (!be.isFormed()) { // a wall was broken while the screen was open
            player.closeContainer();
            MultiblockFeedback.show(level, player, BloomeryBlock.PATTERN, be.getBlockPos(), be.getBlockState().getValue(BloomeryBlock.FACING));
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
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index < PLAYER_START) {
            moved = moveItemStackTo(stack, PLAYER_START, PLAYER_END, true);
        } else if (moveItemStackTo(stack, 0, BloomeryBlockEntity.OUTPUT, false)) { // not the output: merging ignores mayPlace
            moved = true;
        } else if (index < PLAYER_END - 9) {
            moved = moveItemStackTo(stack, PLAYER_END - 9, PLAYER_END, false);
        } else {
            moved = moveItemStackTo(stack, PLAYER_START, PLAYER_END - 9, false);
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
        return this.bloomery.stillValid(player);
    }

    private class FilteredSlot extends Slot {
        FilteredSlot(int index, int x, int y) {
            super(BloomeryMenu.this.bloomery, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return BloomeryBlockEntity.accepts(getContainerSlot(), stack);
        }
    }
}
