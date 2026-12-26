package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** A multiblock that turns liquids into others once a second, shows them in its windows, and keeps them until somebody takes them out of its hatches. */
public abstract class RefiningBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, EnergyHatchOwner, Described {
    private int energyHatches;
    private static final int INTERVAL = 20;
    public static final int CAPACITY = 8 * FluidType.BUCKET_VOLUME;
    /** As many different heights can be seen in the windows. */
    protected static final int STEPS = 32;

    /** How often it looks at its walls when there is nothing to do. */
    private static final int REST = 200;
    private boolean whole;
    private long nextLook;
    private int shown; // what the clients know, as one number

    /** watts is the most it ever needs. */
    protected RefiningBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int watts) {
        super(type, pos, state, new EnergyStore(watts * 2, watts / 10.0));
    }

    /** What a whole one lacks, or null. */
    @Nullable
    protected abstract Component problem();

    /** Looks at its walls right now. */
    protected abstract boolean isWhole(ServerLevel level);

    protected abstract int watts();

    /** Every second, before it looks for a {@link #problem}. */
    protected void prepare() {}

    /** One second of it, when there is no {@link #problem}. */
    protected abstract void work();

    /** Changes with everything that a client can see. */
    protected abstract int look();

    /** The part of its data that a client can see. */
    protected abstract void saveLook(CompoundTag tag, HolderLookup.Provider registries);

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if ((level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        prepare();
        // without power there may be an energy hatch now, and at rest there may be another level
        if (problem() == null || this.energy.energy() < watts() || level.getGameTime() >= this.nextLook) {
            this.whole = isWhole(level);
            this.nextLook = level.getGameTime() + REST;
        }
        boolean works = this.whole && problem() == null; // asked again: now it knows its size
        if (works) {
            this.energy.use(watts());
            work();
            setChanged();
        }
        if (getBlockState().getValue(BlockStateProperties.LIT) != works) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(BlockStateProperties.LIT, works));
        }
        int look = look();
        if (look != this.shown) {
            this.shown = look;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    protected final void findEnergyHatches(MultiblockPattern pattern, Direction facing) {
        this.energyHatches = EnergyHatchBlockEntity.connectAll(this.level, pattern, this.worldPosition, facing, this);
    }

    protected static int step(FluidTank tank) {
        return Mth.positiveCeilDiv(tank.getFluidAmount() * STEPS, tank.getCapacity());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLook(tag, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveLook(tag, registries);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
