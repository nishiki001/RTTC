package io.github.nishiki001.rttc.content.geothermal;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamSource;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Catches the steam of a vent: as much as a small boiler makes, for ever. Machines that touch it come first; pipes and tanks get what is above half. On a gas seam it catches gas, and gives all of it away. */
public class SteamHoodBlockEntity extends BlockEntity implements SteamSource {
    static final int INTERVAL = 10, STEAM = 100, GAS = 10;
    private static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME, READY = CAPACITY / 2;

    final SavedTank steam = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.STEAM) || f.is(ModFluids.PETROLEUM_GAS));
    public final IFluidHandler outlet = TankAccess.drainOnly(this.steam);
    private final Neighbours<IFluidHandler> outside = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    private boolean pressure;

    public SteamHoodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_HOOD.get(), pos, state);
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) != 0) {
            return;
        }
        FluidStack comes = comes();
        if (!comes.isEmpty() && this.steam.getSpace() > 0) {
            this.steam.fill(comes, IFluidHandler.FluidAction.EXECUTE);
        }
        this.pressure |= this.steam.getFluidAmount() >= READY && this.steam.getFluid().is(ModFluids.STEAM);
        int keeps = this.steam.getFluid().is(ModFluids.STEAM) ? READY : 0;
        for (Direction side : Direction.values()) {
            if (this.steam.getFluidAmount() > keeps) {
                TankAccess.move(this.steam, this.outside.at(level, side), this.steam.getFluidAmount() - keeps, false);
            }
        }
    }

    @Override
    public boolean hasPressure() {
        return this.pressure;
    }

    @Override
    public boolean takeSteam() {
        this.pressure = this.pressure && this.steam.drain(BoilerBlockEntity.MB, IFluidHandler.FluidAction.EXECUTE).getAmount() == BoilerBlockEntity.MB;
        return this.pressure;
    }

    @Override
    public Reading reading() {
        return new Reading((double) this.steam.getFluidAmount() / CAPACITY, describe());
    }

    /** What it catches each time, or nothing. */
    private FluidStack comes() {
        BlockState below = this.level.getBlockState(this.worldPosition.below());
        return below.is(ModBlocks.STEAM_VENT) ? new FluidStack(ModFluids.STEAM, STEAM) : below.is(ModBlocks.GAS_SEAM) ? new FluidStack(ModFluids.PETROLEUM_GAS, GAS) : FluidStack.EMPTY;
    }

    @Override
    public Component describe() {
        FluidStack comes = comes();
        return comes.isEmpty() ? Component.translatable("message.rttc.steam_hood.no_vent")
                : Component.translatable("message.rttc.steam_hood." + (this.steam.getSpace() > 0 ? "running" : "full"), comes.getAmount() * 20 / INTERVAL, comes.getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("steam", this.steam.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("pressure", this.pressure);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steam.readFromNBT(registries, tag.getCompound("steam"));
        this.pressure = tag.getBoolean("pressure");
    }
}
