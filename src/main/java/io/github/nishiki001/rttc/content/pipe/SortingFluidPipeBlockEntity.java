package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.cover.PipeCovers;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** What is in the row of a side goes there and nowhere else. Every other fluid goes to the sides whose row is empty. It is an end of the lines around it and no part of any. */
public class SortingFluidPipeBlockEntity extends FluidPipeBlockEntity implements MenuProvider {
    final SidePictures wanted = new SidePictures(this, stack -> FluidUtil.getFluidContained(stack).isPresent(), this::sort);
    /** The sides for each fluid, a bit each. */
    private final Reference2IntMap<Fluid> sides = new Reference2IntOpenHashMap<>();
    private int free = 0b111111;
    private final Neighbours<IFluidHandler> around = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    private final FluidFlow flow = new FluidFlow();
    private boolean busy;
    private long lastFlow;

    public SortingFluidPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SORTING_FLUID_PIPE.get(), pos, state);
        this.flow.limit(SortingFluidPipeBlock.FLOW);
    }

    private void sort() {
        this.sides.clear();
        this.free = 0b111111;
        for (int i = 0; i < this.wanted.getContainerSize(); i++) {
            int side = SidePictures.side(i);
            FluidUtil.getFluidContained(this.wanted.getItem(i)).ifPresent(fluid -> {
                this.sides.mergeInt(fluid.getFluid(), side, (a, b) -> a | b);
                this.free &= ~side;
            });
        }
    }

    /** Never back to where it came from. */
    private int fill(FluidStack fluid, FluidAction action, Direction from, boolean storage) {
        if (this.busy || fluid.isEmpty() || !(this.level instanceof ServerLevel level)) { // busy: it came round in a circle
            return 0;
        }
        this.busy = true;
        try {
            int most = Math.min(fluid.getAmount(), this.flow.left(level.getGameTime())), own = this.sides.getInt(fluid.getFluid()), to = own != 0 ? own : this.free;
            if (most <= 0) {
                return 0;
            }
            FluidShares shares = new FluidShares();
            for (Direction side : Direction.values()) {
                IFluidHandler next = side == from || (to >> side.ordinal() & 1) == 0 || !PipeShapeBlock.isConnected(getBlockState(), side) ? null : this.around.at(level, side);
                if (next != null) {
                    shares.add(level.getBlockState(this.worldPosition.relative(side)), next);
                }
            }
            int taken = shares.fill(fluid.copyWithAmount(most), action, storage);
            if (taken > 0 && action.execute()) {
                this.flow.use(taken);
                if (shown().isEmpty()) {
                    level.scheduleTick(this.worldPosition, getBlockState().getBlock(), FluidNetwork.SHOWN);
                }
                show(level, fluid.copyWithAmount(1));
                this.lastFlow = level.getGameTime();
            }
            return taken;
        } finally {
            this.busy = false;
        }
    }

    boolean isFlowing(long now) {
        return now - this.lastFlow < FluidNetwork.SHOWN;
    }

    @Nullable
    public IFluidHandler entrance(@Nullable Direction side) {
        return side == null || PipeCovers.isClosed(this.level, this.worldPosition, side) ? null : (FluidPassage) (fluid, action, storage) -> fill(fluid, action, side, storage);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SortingPipeMenu(id, inventory, this.wanted);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.wanted.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.wanted.load(tag, registries);
    }
}
