package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.kinetic.Neighbours;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** In the wall of a quantum storage device, which does all the work. It gives out what it holds at the side that looks away from the cube. */
public abstract class PortBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;

    /** What that means is up to the port. */
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final Neighbours<IItemHandler> outside = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);

    protected PortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The pipe or machine there, or null. */
    protected IItemHandler outside(ServerLevel level, Direction out) {
        return this.outside.at(level, out);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
    }
}
