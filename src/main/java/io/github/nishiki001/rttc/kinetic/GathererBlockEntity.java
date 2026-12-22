package io.github.nishiki001.rttc.kinetic;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A machine that gets things, mostly by breaking blocks in the world, and puts them out at its {@link #outlet}. It waits, and needs no power, while that is full. */
public abstract class GathererBlockEntity extends BlockEntity implements KineticMachine {
    private final int power;
    private final Output output = new Output(this);
    private long lastTick;

    protected GathererBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int power) {
        super(type, pos, state);
        this.power = power;
    }

    /** Whether it has a reason to turn at all, apart from what it holds. */
    protected boolean isReady() {
        return true;
    }

    /** The side where things come out. */
    public Direction outlet() {
        return getBlockState().getValue(FacingMachineBlock.FACING);
    }

    /** Every tick, also while it waits. */
    protected void look(ServerLevel level) {}

    /** Only while there is room for more. */
    protected abstract void work(ServerLevel level);

    @Override
    public int demand() {
        return isReady() && this.output.isEmpty() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.power : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component problem() {
        return this.output.isEmpty() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    public final void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        look(level);
        if (this.output.isEmpty()) {
            work(level);
        } else {
            this.output.tick(level, outlet());
        }
    }

    /** Out at the outlet; it keeps what has no room there. */
    protected final void put(ServerLevel level, List<ItemStack> stacks) {
        this.output.put(level, outlet(), stacks);
    }

    /** When the machine is broken. */
    public void dropContents() {
        this.output.drop();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.output.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.output.load(tag, registries);
    }
}
