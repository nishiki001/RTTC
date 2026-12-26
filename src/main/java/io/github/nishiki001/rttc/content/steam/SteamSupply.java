package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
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
    /** Enough for 6 seconds, because an actuator on a slow shaft brings it only every few seconds. */
    static final int TICKS = 120;

    private final int users;
    private final FluidTank buffer;
    /** For pipes. */
    public final IFluidHandler inlet;
    @Nullable
    private SteamSource boiler; // only good for the tick it was found in
    private boolean running;

    public SteamSupply(BlockEntity machine) {
        this(machine, 1);
    }

    /** For a machine that uses as much as several others. Steam for more than one only comes through pipes. */
    public SteamSupply(BlockEntity machine, int users) {
        this.users = users;
        this.buffer = new SavedTank(machine, TICKS * users * BoilerBlockEntity.MB, f -> f.is(ModFluids.STEAM));
        this.inlet = TankAccess.fillOnly(this.buffer);
    }

    /** Every tick, before anything else. */
    public void look(ServerLevel level, BlockPos pos) {
        this.boiler = this.users == 1 ? SteamSource.at(level, pos) : null;
        this.running = this.boiler != null ? this.boiler.hasPressure()
                : this.buffer.getFluidAmount() >= (this.running ? this.users * BoilerBlockEntity.MB : this.buffer.getCapacity() / 2); // or too little of it would make it stutter
    }

    public boolean isRunning() {
        return this.running;
    }

    /** One tick's worth of steam, right after {@link #look}. */
    public boolean use() {
        return use(1);
    }

    /** As much as this many users need in a tick. */
    public boolean use(int users) {
        this.running = this.running && (this.boiler != null ? this.boiler.takeSteam()
                : this.buffer.drain(users * BoilerBlockEntity.MB, IFluidHandler.FluidAction.EXECUTE).getAmount() == users * BoilerBlockEntity.MB);
        return this.running;
    }

    @Nullable
    public Component problem() {
        return this.running ? null : Component.translatable(this.users > 1 ? "message.rttc.steam.no_pipe" : this.boiler == null ? "message.rttc.steam.no_boiler" : "message.rttc.steam.no_steam");
    }

    /** What is in the pipes' buffer, or in the boiler that it stands on. */
    public void panel(Panel panel) {
        panel.fluid(ModFluids.STEAM, () -> this.boiler != null ? this.boiler.reading().part() : (double) this.buffer.getFluidAmount() / this.buffer.getCapacity(),
                () -> this.boiler != null ? this.boiler.describe() : Component.translatable("gui.rttc.panel.tank", ModFluids.STEAM.get().getFluidType().getDescription(), this.buffer.getFluidAmount(), this.buffer.getCapacity()));
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("steam", this.buffer.writeToNBT(registries, new CompoundTag()));
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        this.buffer.readFromNBT(registries, tag.getCompound("steam"));
    }
}
