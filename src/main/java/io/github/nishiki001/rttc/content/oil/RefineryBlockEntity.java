package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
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
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Once a second it makes diesel and tar out of a little oil. Tar that has no room is burnt off, so it can never block the diesel. */
public class RefineryBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, Described {
    public static final int WATTS = 4000;
    private static final int INTERVAL = 20;
    /** How long it waits when there is nothing to do and nobody has taken what is in it. */
    private static final int REST = 200;
    /** In mB, each time. */
    public static final int OIL = 100, DIESEL = 70, TAR = 20;
    public static final int CAPACITY = 8 * FluidType.BUCKET_VOLUME;
    /** As many different heights can be seen in the windows. */
    private static final int STEPS = 32;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    public final FluidTank oil = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.OIL.source)), diesel = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.DIESEL.source)),
            tar = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.TAR.source));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.oil), dieselOutlet = TankAccess.drainOnly(this.diesel), tarOutlet = TankAccess.drainOnly(this.tar);
    private final MultiblockWatch watch = new MultiblockWatch(RefineryBlock.PATTERN);
    private boolean burningTar;
    private long nextPush;
    private int shown; // what the clients know, as one number

    public RefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REFINERY.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if ((level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        Direction facing = getBlockState().getValue(RefineryBlock.FACING);
        boolean ready = problem() == null, pushes = (!this.diesel.isEmpty() || !this.tar.isEmpty()) && (ready || level.getGameTime() >= this.nextPush);
        boolean formed = (ready || pushes) && this.watch.now(level, this.worldPosition, facing) == MultiblockPattern.Status.FORMED;
        boolean works = formed && ready;
        if (works) {
            this.energy.use(WATTS);
            this.oil.drain(OIL, IFluidHandler.FluidAction.EXECUTE);
            this.diesel.fill(new FluidStack(ModFluids.DIESEL.source, DIESEL), IFluidHandler.FluidAction.EXECUTE);
            this.burningTar = this.tar.fill(new FluidStack(ModFluids.TAR.source, TAR), IFluidHandler.FluidAction.EXECUTE) < TAR;
        }
        if (formed && !(push(level, RefineryBlock.dieselHatch(this.worldPosition, facing), this.diesel) | push(level, RefineryBlock.tarHatch(this.worldPosition, facing), this.tar))) {
            this.nextPush = level.getGameTime() + REST;
        }
        if (getBlockState().getValue(RefineryBlock.LIT) != works) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RefineryBlock.LIT, works));
        }
        int look = (step(this.diesel) * (STEPS + 1) + step(this.tar)) * 2 + (this.burningTar ? 1 : 0);
        if (look != this.shown) {
            this.shown = look;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static int step(FluidTank tank) {
        return Mth.positiveCeilDiv(tank.getFluidAmount() * STEPS, tank.getCapacity());
    }

    /** Whether somebody took some of it. */
    private static boolean push(ServerLevel level, BlockPos hatch, FluidTank tank) {
        return !tank.isEmpty() && level.isLoaded(hatch) && level.getBlockEntity(hatch) instanceof FluidHatchBlockEntity outlet && outlet.push(level, tank);
    }

    /** What a whole one lacks. */
    @Nullable
    private String problem() {
        return this.oil.getFluidAmount() < OIL ? "no_oil" : this.diesel.getSpace() < DIESEL ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        return Component.translatable("message.rttc.refinery." + (problem != null ? problem : this.burningTar ? "burning" : "running"), buckets(this.oil), buckets(this.diesel), buckets(this.tar));
    }

    private static String buckets(FluidTank tank) {
        return String.format(Locale.ROOT, "%.1f", tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME);
    }

    public boolean isBurningTar() {
        return this.burningTar;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(RefineryBlock.FACING);
        return hatch.equals(RefineryBlock.oilHatch(this.worldPosition, facing)) ? this.inlet : hatch.equals(RefineryBlock.dieselHatch(this.worldPosition, facing)) ? this.dieselOutlet
                : hatch.equals(RefineryBlock.tarHatch(this.worldPosition, facing)) ? this.tarOutlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLook(tag, registries);
        tag.put("oil", this.oil.writeToNBT(registries, new CompoundTag()));
    }

    private void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("diesel", this.diesel.writeToNBT(registries, new CompoundTag()));
        tag.put("tar", this.tar.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("burning_tar", this.burningTar);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.oil.readFromNBT(registries, tag.getCompound("oil"));
        this.diesel.readFromNBT(registries, tag.getCompound("diesel"));
        this.tar.readFromNBT(registries, tag.getCompound("tar"));
        this.burningTar = tag.getBoolean("burning_tar");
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

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.oil).tank(this.diesel).tank(this.tar);
    }
}
