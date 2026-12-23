package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Burns a liquid, but only while somebody needs the power. What it burns and how strong it is depends on its block's {@link FluidGeneratorBlock.Kind}. */
public class FluidGeneratorBlockEntity extends ElectricBlockEntity implements Described {
    private final FluidGeneratorBlock.Kind kind;

    public final FluidTank fuel = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, this::burns);
    public final IFluidHandler inlet = TankAccess.fillOnly(this.fuel);
    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private int burning;
    private boolean charging = true;

    public FluidGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_GENERATOR.get(), pos, state, new EnergyStore(2 * kind(state).watts, kind(state).watts / 20.0));
        this.kind = kind(state);
    }

    private static FluidGeneratorBlock.Kind kind(BlockState state) {
        return ((FluidGeneratorBlock) state.getBlock()).kind;
    }

    private boolean burns(FluidStack fluid) {
        return this.kind.ticks(fluid) > 0;
    }

    @Override
    public void serverTick() {
        this.charging = this.energy.needsMore(this.charging);
        boolean lit = this.charging && burn();
        if (lit != getBlockState().getValue(FluidGeneratorBlock.LIT)) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(FluidGeneratorBlock.LIT, lit));
        }
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    private boolean burn() {
        if (this.burning == 0) {
            if (this.fuel.isEmpty()) {
                return false;
            }
            this.burning = this.kind.ticks(this.fuel.drain(1, IFluidHandler.FluidAction.EXECUTE));
        }
        this.burning--;
        this.energy.add(this.kind.watts / 20.0);
        this.level.blockEntityChanged(this.worldPosition);
        return true;
    }

    @Override
    public Component describe() {
        if (this.fuel.isEmpty() && this.burning == 0) {
            return Component.translatable("message.rttc." + this.kind.name + ".no_fuel");
        }
        return Component.translatable("message.rttc.fluid_generator." + (this.charging ? "running" : "idle"), this.kind.watts, this.fuel.isEmpty() ? "" : this.fuel.getFluid().getHoverName(),
                String.format(Locale.ROOT, "%.1f", this.fuel.getFluidAmount() / (float) FluidType.BUCKET_VOLUME));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("fuel", this.fuel.writeToNBT(registries, new CompoundTag()));
        tag.putInt("burning", this.burning);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fuel.readFromNBT(registries, tag.getCompound("fuel"));
        this.burning = tag.getInt("burning");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.fuel);
    }
}
