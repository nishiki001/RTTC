package io.github.nishiki001.rttc.content.salt;

import io.github.nishiki001.rttc.content.comfort.HotTubBlock;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Works once a second. */
public class EvaporatorBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** In mB of brine a second; both together add up. */
    public static final int SUN = 50, FIRE = 25;
    /** So much more the sun makes on a salt flat. */
    static final int ON_SALT = 2;
    /** How much water becomes one of brine. */
    static final int WATER = 2;
    private static final int INTERVAL = 20, CAPACITY = 8 * FluidType.BUCKET_VOLUME;

    private final SavedTank water = new SavedTank(this, CAPACITY, f -> f.is(FluidTags.WATER));
    private final SavedTank brine = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.BRINE.source));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.brine);

    public EvaporatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EVAPORATOR.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        BlockState state = getBlockState();
        boolean works = false, filled = false;
        if ((!this.water.isEmpty() || !this.brine.isEmpty())
                && EvaporatorBlock.PATTERN.status(level, this.worldPosition, state.getValue(EvaporatorBlock.FACING)) == MultiblockPattern.Status.FORMED) {
            filled = true;
            int made = Math.min(rate(level), Math.min(this.brine.getSpace(), this.water.getFluidAmount() / WATER));
            if (made > 0) {
                works = true;
                this.water.drain(made * WATER, IFluidHandler.FluidAction.EXECUTE);
                this.brine.fill(new FluidStack(ModFluids.BRINE.source, made), IFluidHandler.FluidAction.EXECUTE);
            }
            push(level, state);
        }
        BlockState next = state.setValue(EvaporatorBlock.LIT, works).setValue(EvaporatorBlock.FILLED, filled);
        if (next != state) {
            level.setBlockAndUpdate(this.worldPosition, next);
        }
    }

    /** What the sun above and a fire below make, in mB of brine a second. */
    private int rate(ServerLevel level) {
        BlockPos middle = EvaporatorBlock.middle(getBlockState(), this.worldPosition), pan = middle.above();
        boolean sun = level.dimensionType().hasSkyLight() && level.isDay() && level.canSeeSky(pan) && !level.isRainingAt(pan);
        boolean fire = BlockPos.betweenClosedStream(middle.offset(-1, -1, -1), middle.offset(1, -1, 1)).anyMatch(pos -> HotTubBlock.warms(level.getBlockState(pos)));
        return (!sun ? 0 : isOnSalt(level, middle.below()) ? ON_SALT * SUN : SUN) + (fire ? FIRE : 0);
    }

    /** All of the nine blocks under its middle. */
    private static boolean isOnSalt(ServerLevel level, BlockPos below) {
        return BlockPos.betweenClosedStream(below.offset(-1, 0, -1), below.offset(1, 0, 1)).allMatch(pos -> level.getBlockState(pos).is(ModBlocks.SALT_CRUST));
    }

    private void push(ServerLevel level, BlockState state) {
        BlockPos middle = EvaporatorBlock.middle(state, this.worldPosition);
        Direction side = state.getValue(EvaporatorBlock.FACING).getClockWise();
        for (int way = -EvaporatorBlock.RADIUS; way <= EvaporatorBlock.RADIUS; way += 2 * EvaporatorBlock.RADIUS) {
            if (!this.brine.isEmpty() && level.getBlockEntity(middle.relative(side, way)) instanceof FluidHatchBlockEntity hatch) {
                hatch.push(level, this.brine);
            }
        }
    }

    @Override
    public Component describe() {
        String now = getBlockState().getValue(EvaporatorBlock.LIT) ? "running" : this.brine.getSpace() == 0 ? "full" : this.water.getFluidAmount() < WATER ? "no_water" : "cold";
        return Component.translatable("message.rttc.evaporator." + now, this.level instanceof ServerLevel server ? rate(server) : 0);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(EvaporatorBlock.FACING);
        BlockPos middle = EvaporatorBlock.middle(getBlockState(), this.worldPosition);
        return hatch.equals(middle.relative(facing.getOpposite(), EvaporatorBlock.RADIUS)) ? this.inlet
                : hatch.equals(middle.relative(facing.getClockWise(), EvaporatorBlock.RADIUS)) || hatch.equals(middle.relative(facing.getCounterClockWise(), EvaporatorBlock.RADIUS)) ? this.outlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("brine", this.brine.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.brine.readFromNBT(registries, tag.getCompound("brine"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.water).tank(this.brine);
    }
}
