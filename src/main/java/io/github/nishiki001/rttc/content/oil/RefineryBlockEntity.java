package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.SeveralTanks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Makes rocket fuel out of kerosene, or out of twice as much ethanol for those who would rather have a field than a well.
 * With the button on its screen it makes biodiesel out of plant oil and a little ethanol instead. What it needs goes in at the left.
 */
public class RefineryBlockEntity extends RefiningBlockEntity {
    public static final int WATTS = 4000, BIO_WATTS = 2000;
    /** In mB a second: this much of either fuel. Rocket fuel takes as much kerosene, or this much ethanol. */
    public static final int AMOUNT = 50, ETHANOL = 100;
    /** For biodiesel. It makes as much as goes in. */
    public static final int BIO_ETHANOL = 10, BIO_OIL = AMOUNT - BIO_ETHANOL;

    private boolean bio;
    /** Kerosene or plant oil, whichever it needs. */
    public final FluidTank raw = new SavedTank(this, CAPACITY, f -> f.is(this.bio ? ModFluids.PLANT_OIL.source : ModFluids.KEROSENE.source));
    public final FluidTank ethanol = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.ETHANOL.source)), fuel = new SavedTank(this, CAPACITY, f -> f.is(product()));
    private final IFluidHandler inlet = SeveralTanks.of(TankAccess.fillOnly(this.raw), TankAccess.fillOnly(this.ethanol)), outlet = TankAccess.drainOnly(this.fuel);

    public RefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REFINERY.get(), pos, state, WATTS);
    }

    private Direction facing() {
        return getBlockState().getValue(RefineryBlock.FACING);
    }

    private Fluid product() {
        return this.bio ? ModFluids.BIODIESEL.source.get() : ModFluids.ROCKET_FUEL.source.get();
    }

    /** What the other fuel was made of is poured away, or it would block the tanks or get into the wrong pipe. */
    public void change() {
        this.bio = !this.bio;
        this.raw.setFluid(FluidStack.EMPTY);
        this.fuel.setFluid(FluidStack.EMPTY);
        setChanged();
    }

    @Nullable
    private String lacks() {
        if (this.bio) {
            return this.raw.getFluidAmount() < BIO_OIL ? "no_plant_oil" : this.ethanol.getFluidAmount() < BIO_ETHANOL ? "no_ethanol" : null;
        }
        return this.raw.getFluidAmount() < AMOUNT && this.ethanol.getFluidAmount() < ETHANOL ? "no_kerosene" : null;
    }

    @Nullable
    @Override
    protected Component problem() {
        String lacks = lacks(), problem = lacks != null ? lacks : this.fuel.getSpace() < AMOUNT ? "full" : this.energy.energy() < watts() ? "no_power" : null;
        return problem == null ? null : Component.translatable("message.rttc.refinery." + problem, watts() / 1000);
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        if (RefineryBlock.PATTERN.status(level, this.worldPosition, facing()) != MultiblockPattern.Status.FORMED) {
            return false;
        }
        findEnergyHatches(RefineryBlock.PATTERN, facing());
        return true;
    }

    @Override
    protected int watts() {
        return this.bio ? BIO_WATTS : WATTS;
    }

    @Override
    protected void work() {
        if (this.bio) {
            this.raw.drain(BIO_OIL, IFluidHandler.FluidAction.EXECUTE);
            this.ethanol.drain(BIO_ETHANOL, IFluidHandler.FluidAction.EXECUTE);
        } else if (this.raw.getFluidAmount() >= AMOUNT) {
            this.raw.drain(AMOUNT, IFluidHandler.FluidAction.EXECUTE);
        } else {
            this.ethanol.drain(ETHANOL, IFluidHandler.FluidAction.EXECUTE);
        }
        this.fuel.fill(new FluidStack(product(), AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected boolean hasProducts() {
        return !this.fuel.isEmpty();
    }

    @Override
    protected boolean push(ServerLevel level) {
        return push(level, RefineryBlock.rightHatch(this.worldPosition, facing()), this.fuel);
    }

    @Override
    protected int look() {
        return (step(this.raw) * (STEPS + 1) + step(this.ethanol)) * (STEPS + 1) + step(this.fuel);
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable("message.rttc.refinery." + (this.bio ? "makes_biodiesel" : "running"));
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(RefineryBlock.rightHatch(this.worldPosition, facing())) ? this.outlet
                : hatch.equals(RefineryBlock.leftHatch(this.worldPosition, facing())) ? this.inlet : null;
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("bio", this.bio);
        tag.put("raw", this.raw.writeToNBT(registries, new CompoundTag()));
        tag.put("ethanol", this.ethanol.writeToNBT(registries, new CompoundTag()));
        tag.put("fuel", this.fuel.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.bio = tag.getBoolean("bio");
        this.raw.readFromNBT(registries, tag.getCompound("raw"));
        this.ethanol.readFromNBT(registries, tag.getCompound("ethanol"));
        this.fuel.readFromNBT(registries, tag.getCompound("fuel"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.raw).tank(this.ethanol).tank(this.fuel).button(() -> Component.translatable("gui.rttc.refinery.makes", new FluidStack(product(), 1).getHoverName()), player -> change());
    }
}
