package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

public class ItemHatchBlockEntity extends HatchBlockEntity<IItemHandler> {
    /** What pipes and hoppers see; what they may do with it is up to the machine. */
    public final IItemHandler items = new Behind();

    public ItemHatchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_HATCH.get(), pos, state);
    }

    @Override
    protected IItemHandler behind(HatchedMultiblock machine) {
        return machine.itemsBehind(this.worldPosition);
    }

    private IItemHandler find() {
        IItemHandler items = this.controller != null && this.level instanceof ServerLevel server ? at(server, this.controller) : null;
        return items == null ? EmptyItemHandler.INSTANCE : items;
    }

    /** Asks every time, so that pipes can keep it. A slot may be gone by the time they use it. */
    private final class Behind implements IItemHandler {
        @Override
        public int getSlots() {
            return find().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            IItemHandler items = find();
            return slot < items.getSlots() ? items.getStackInSlot(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            IItemHandler items = find();
            return slot < items.getSlots() ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            IItemHandler items = find();
            return slot < items.getSlots() ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            IItemHandler items = find();
            return slot < items.getSlots() ? items.getSlotLimit(slot) : 0;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            IItemHandler items = find();
            return slot < items.getSlots() && items.isItemValid(slot, stack);
        }
    }
}
