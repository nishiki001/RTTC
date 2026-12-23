package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Locale;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal, and rests while that is full or a redstone signal says so. */
public class DieselGeneratorBlockEntity extends BlockEntity implements HatchedMultiblock, ElectricBlock.Ticking, Described {
    public static final int WATTS = 24_000;
    /** It takes a sip of diesel for so many ticks: 24 mB a second. */
    private static final int SIP = 6, SIP_TICKS = 5;

    public final FluidTank diesel = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.DIESEL.source));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.diesel);
    private final MultiblockWatch watch = new MultiblockWatch(DieselGeneratorBlock.PATTERN);
    /** On the client. */
    public final Spin spin = new Spin(36);
    private int burning;
    private boolean charging = true;

    public DieselGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIESEL_GENERATOR.get(), pos, state);
    }

    @Override
    public void serverTick() {
        Level level = this.level;
        boolean lit = run(level);
        if (getBlockState().getValue(DieselGeneratorBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(DieselGeneratorBlock.LIT, lit));
        }
    }

    private boolean run(Level level) {
        if (this.burning == 0 && this.diesel.getFluidAmount() < SIP) {
            return false;
        }
        Direction facing = getBlockState().getValue(DieselGeneratorBlock.FACING);
        PowerTerminalBlockEntity terminal = PowerTerminalBlockEntity.of(level, this.watch, this.worldPosition, facing, this.worldPosition.relative(facing.getOpposite(), DieselGeneratorBlock.LENGTH));
        if (terminal == null || level.hasNeighborSignal(this.worldPosition)) {
            return false;
        }
        this.charging = terminal.energy.needsMore(this.charging);
        if (!this.charging) {
            return false;
        }
        if (this.burning == 0) {
            this.diesel.drain(SIP, IFluidHandler.FluidAction.EXECUTE);
            this.burning = SIP_TICKS;
        }
        this.burning--;
        terminal.energy.add(WATTS / 20.0);
        level.blockEntityChanged(terminal.getBlockPos());
        level.blockEntityChanged(this.worldPosition);
        return true;
    }

    @Override
    public Component describe() {
        String state = this.level.hasNeighborSignal(this.worldPosition) ? "stopped" : this.burning == 0 && this.diesel.getFluidAmount() < SIP ? "no_fuel" : this.charging ? "running" : "idle";
        return Component.translatable("message.rttc.diesel_generator." + state, WATTS, String.format(Locale.ROOT, "%.1f", this.diesel.getFluidAmount() / (float) FluidType.BUCKET_VOLUME));
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        BlockPos back = this.worldPosition.relative(getBlockState().getValue(DieselGeneratorBlock.FACING).getOpposite(), DieselGeneratorBlock.LENGTH);
        return hatch.equals(back.above()) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("diesel", this.diesel.writeToNBT(registries, new CompoundTag()));
        tag.putInt("burning", this.burning);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.diesel.readFromNBT(registries, tag.getCompound("diesel"));
        this.burning = tag.getInt("burning");
    }
}
