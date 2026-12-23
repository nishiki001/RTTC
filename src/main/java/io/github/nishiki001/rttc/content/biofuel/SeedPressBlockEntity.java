package io.github.nishiki001.rttc.content.biofuel;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricProcessorBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Presses oil out of seeds, and gives it to the pipes and tanks around it. */
public class SeedPressBlockEntity extends ElectricProcessorBlockEntity implements Panelled, Described {
    public static final int WATTS = 500, TICKS = 10;
    private static final int INTERVAL = 20;

    public final SavedTank oil = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.PLANT_OIL.source));
    public final IFluidHandler outlet = TankAccess.drainOnly(this.oil);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    public SeedPressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEED_PRESS.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.HONEY_BLOCK_SLIDE);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return PlantOil.of(stack) > 0 ? Optional.of(new Made(ItemStack.EMPTY, 1, List.of())) : Optional.empty();
    }

    @Override
    protected boolean hasRoom() {
        return super.hasRoom() && this.oil.getSpace() >= PlantOil.of(getItem(INPUT));
    }

    @Override
    protected void finished(ServerLevel level, ItemStack input) {
        this.oil.fill(new FluidStack(ModFluids.PLANT_OIL.source, PlantOil.of(input)), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public void serverTick() {
        super.serverTick();
        if (!this.oil.isEmpty() && Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            this.oil.push((ServerLevel) this.level, this.tanks);
        }
    }

    @Override
    public IFluidHandler bucketTank() {
        return this.outlet;
    }

    @Override
    public Component describe() {
        return !isWorking() ? Component.translatable("gui.rttc.electric.idle", WATTS)
                : this.port.received() == 0 ? Component.translatable("gui.rttc.electric.no_power", WATTS)
                : Component.translatable("gui.rttc.electric.power", this.port.received(), WATTS, (int) Math.round(this.port.loss() * 100));
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.ENERGY, () -> (double) this.port.received() / WATTS, this::describe).in(new InvWrapper(this), INPUT).progress(this::progress).tank(this.oil);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("oil", this.oil.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.oil.readFromNBT(registries, tag.getCompound("oil"));
    }
}
