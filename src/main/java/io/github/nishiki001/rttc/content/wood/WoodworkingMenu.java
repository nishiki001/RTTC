package io.github.nishiki001.rttc.content.wood;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModMenus;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Two kinds of planks in, and one of {@link ModBlocks#WOODWORK} to choose. Works like vanilla's stonecutter. */
public class WoodworkingMenu extends AbstractContainerMenu {
    public static final int INPUT_X = 20, FIRST_Y = 23, SECOND_Y = 43;
    private static final int RESULT = 2, OWN = 3, MAIN = 27, ALL = 36;

    private final ContainerLevelAccess access;
    private final DataSlot chosen = DataSlot.standalone();
    private final Container planks = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();
    private long lastSound;

    public WoodworkingMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public WoodworkingMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.WOODWORKING_BENCH.get(), id);
        this.access = access;
        addSlot(new PlankSlot(0, FIRST_Y));
        addSlot(new PlankSlot(1, SECOND_Y));
        addSlot(new Slot(this.result, 0, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                stack.onCraftedBy(player.level(), player, stack.getCount());
                int each = ModBlocks.WOODWORK.get(WoodworkingMenu.this.chosen.get()).get().planks;
                WoodworkingMenu.this.planks.removeItem(0, each);
                WoodworkingMenu.this.planks.removeItem(1, each);
                access.execute((level, pos) -> {
                    if (WoodworkingMenu.this.lastSound != level.getGameTime()) {
                        level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1, 0.8F);
                        WoodworkingMenu.this.lastSound = level.getGameTime();
                    }
                });
                super.onTake(player, stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
        addDataSlot(this.chosen);
    }

    public int chosen() {
        return this.chosen.get();
    }

    /** What it would give, or nothing while there aren't enough planks of both kinds. */
    public ItemStack preview(int product) {
        Wood first = wood(0), second = wood(1);
        TwoWoodsBlock block = ModBlocks.WOODWORK.get(product).get();
        boolean enough = this.planks.getItem(0).getCount() >= block.planks && this.planks.getItem(1).getCount() >= block.planks;
        return first == null || second == null || !enough ? ItemStack.EMPTY : block.stack(first, second, block.makes);
    }

    @Nullable
    private Wood wood(int slot) {
        return Wood.of(this.planks.getItem(slot));
    }

    @Override
    public void slotsChanged(Container container) {
        this.result.setItem(0, preview(this.chosen.get()));
        broadcastChanges();
    }

    /** The buttons, one for each product. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= ModBlocks.WOODWORK.size()) {
            return false;
        }
        this.chosen.set(id);
        slotsChanged(this.planks);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.WOODWORKING_BENCH.get());
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem(), before = stack.copy();
        boolean moved;
        if (index < OWN) {
            moved = moveItemStackTo(stack, OWN, OWN + ALL, index == RESULT);
        } else {
            moved = Wood.of(stack) != null && moveItemStackTo(stack, 0, RESULT, false)
                    || (index < OWN + MAIN ? moveItemStackTo(stack, OWN + MAIN, OWN + ALL, false) : moveItemStackTo(stack, OWN, OWN + MAIN, false));
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (index == RESULT) {
            player.drop(stack, false); // the last one if only one had room
            slot.onTake(player, before);
        } else if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return before;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> clearContainer(player, this.planks));
    }

    private final class PlankSlot extends Slot {
        PlankSlot(int index, int y) {
            super(WoodworkingMenu.this.planks, index, INPUT_X, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return Wood.of(stack) != null;
        }
    }
}
