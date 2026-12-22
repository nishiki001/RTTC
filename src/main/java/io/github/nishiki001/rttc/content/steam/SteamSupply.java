package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Steam for a machine: straight from a boiler that touches it, or else what pipes bring. */
public final class SteamSupply {
    /** Enough for 2 seconds, because pipes bring it twice a second. */
    private static final int BUFFER = 40 * BoilerBlockEntity.MB;

    private final FluidTank buffer;
    /** For pipes. */
    public final IFluidHandler inlet;
    @Nullable
    private BoilerBlockEntity boiler; // only good for the tick it was found in
    private boolean running;

    public SteamSupply(BlockEntity machine) {
        this.buffer = new FluidTank(BUFFER, f -> f.is(ModFluids.STEAM)) {
            @Override
            protected void onContentsChanged() {
                if (machine.getLevel() != null) {
                    machine.getLevel().blockEntityChanged(machine.getBlockPos());
                }
            }
        };
        this.inlet = TankAccess.fillOnly(this.buffer);
    }

    /** Every tick, before anything else. */
    public void look(ServerLevel level, BlockPos pos) {
        this.boiler = BoilerBlockEntity.at(level, pos);
        this.running = this.boiler != null ? this.boiler.hasPressure()
                : this.buffer.getFluidAmount() >= (this.running ? BoilerBlockEntity.MB : BUFFER / 2); // or too little of it would make it stutter
    }

    public boolean isRunning() {
        return this.running;
    }

    /** One tick's worth of steam, right after {@link #look}. */
    public boolean use() {
        this.running = this.running && (this.boiler != null ? this.boiler.takeSteam()
                : this.buffer.drain(BoilerBlockEntity.MB, IFluidHandler.FluidAction.EXECUTE).getAmount() == BoilerBlockEntity.MB);
        return this.running;
    }

    @Nullable
    public Component problem() {
        return this.running ? null : Component.translatable(this.boiler == null ? "message.rttc.steam.no_boiler" : "message.rttc.steam.no_steam");
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("steam", this.buffer.writeToNBT(registries, new CompoundTag()));
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        this.buffer.readFromNBT(registries, tag.getCompound("steam"));
    }
}
