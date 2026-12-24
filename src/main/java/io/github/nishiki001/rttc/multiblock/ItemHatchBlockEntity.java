package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

public class ItemHatchBlockEntity extends HatchBlockEntity<IItemHandler> {
    /** What pipes and hoppers see; what they may do with it is up to the machine. */
    public final IItemHandler items = new Behind();
    private final Neighbours<IItemHandler> outside = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);

    public ItemHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_HATCH.get(), pos, state);
    }

    /** For the controller: tries it with the pipes and inventories around this hatch, one after the other. Returns whether any took something. */
    public boolean push(ServerLevel level, Predicate<IItemHandler> give) {
        boolean taken = false;
        for (Direction side : Direction.values()) {
            IItemHandler to = this.outside.at(level, side);
            taken |= to != null && give.test(to);
        }
        return taken;
    }

    /** From one inventory to another. Returns how many stacks it moved, whole or not. */
    public static int move(IItemHandler from, IItemHandler to, int most) {
        return move(from, to, most, stack -> true);
    }

    /** Only what is wanted. */
    public static int move(IItemHandler from, IItemHandler to, int most, Predicate<ItemStack> wanted) {
        int moved = 0;
        for (int slot = 0; slot < from.getSlots() && moved < most; slot++) {
            ItemStack there = from.extractItem(slot, Integer.MAX_VALUE, true);
            if (there.isEmpty() || !wanted.test(there)) {
                continue;
            }
            int fits = there.getCount() - ItemHandlerHelper.insertItemStacked(to, there, true).getCount();
            if (fits > 0) {
                ItemHandlerHelper.insertItemStacked(to, from.extractItem(slot, fits, false), false);
                moved++;
            }
        }
        return moved;
    }

    @Override
    protected IItemHandler behind(HatchedMultiblock machine) {
        return machine.itemsBehind(this.worldPosition);
    }

    private IItemHandler findItems() {
        IItemHandler items = find();
        return items == null ? EmptyItemHandler.INSTANCE : items;
    }

    /** Asks every time, so that pipes can keep it. A slot may be gone by the time they use it. */
    private final class Behind implements IItemHandler {
        @Override
        public int getSlots() {
            return findItems().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            IItemHandler items = findItems();
            return slot < items.getSlots() ? items.getStackInSlot(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            IItemHandler items = findItems();
            return slot < items.getSlots() ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            IItemHandler items = findItems();
            return slot < items.getSlots() ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            IItemHandler items = findItems();
            return slot < items.getSlots() ? items.getSlotLimit(slot) : 0;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            IItemHandler items = findItems();
            return slot < items.getSlots() && items.isItemValid(slot, stack);
        }
    }
}
