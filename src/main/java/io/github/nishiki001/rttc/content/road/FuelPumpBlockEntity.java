package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.content.rail.DieselLocomotive;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Looks around once a second, and only if it has any. */
public class FuelPumpBlockEntity extends BlockEntity implements Panelled, Described, Reading.Source {
    public static final int BUCKETS = 16;
    /** In blocks to every side. */
    public static final int RANGE = 3;
    private static final int INTERVAL = 20;

    public final FluidTank tank = DieselTank.of(this, BUCKETS * FluidType.BUCKET_VOLUME, fluid -> DieselTank.isDiesel(fluid) || fluid.is(ModFluids.HELIUM));

    public FuelPumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEL_PUMP.get(), pos, state);
    }

    void serverTick() {
        if (!this.tank.isEmpty() && Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            pump();
        }
    }

    public void pump() {
        for (Entity vehicle : this.level.getEntities((Entity) null, new AABB(this.worldPosition).inflate(RANGE, 1, RANGE), entity -> entity instanceof DrivenVehicle || entity instanceof DieselLocomotive)) {
            IFluidHandler to = vehicle.getCapability(Capabilities.FluidHandler.ENTITY, null);
            if (to != null && !FluidUtil.tryFluidTransfer(to, this.tank, FluidType.BUCKET_VOLUME, true).isEmpty()) {
                this.level.playSound(null, this.worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.5F, 0.8F);
            }
        }
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.fuel_pump", this.tank.isEmpty() ? ModFluids.DIESEL.source.get().getFluidType().getDescription() : this.tank.getFluid().getHoverName(), String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS);
    }

    @Override
    public Reading reading() {
        return new Reading(this.tank.getFluidAmount() / (double) this.tank.getCapacity(), describe());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("diesel", this.tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("diesel"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank);
    }
}
