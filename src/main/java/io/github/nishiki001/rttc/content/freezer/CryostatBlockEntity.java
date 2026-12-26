package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.Cooling;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Lets nitrogen in once a second, more of it while the cable is still warm, and writes down how the cable is doing. Several of them on one cable share the work. */
public class CryostatBlockEntity extends BlockEntity implements Panelled, Described {
    /** Enough for the longest cable. */
    private static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME;
    private static final int INTERVAL = 20, SAMPLE = 5;
    /** In K, each time at most. */
    static final double STEP = 15;
    /** What a cold cable gets warmer in a second: that costs 1 mB for each block, and more than four times as much is never needed at once. */
    private static final double SECOND = 1.12, MOST = 4;
    /** The scales of the graphs: with room for the number at the top, and for the temperature the finest one that everything fits into. */
    private static final double ROOM_ABOVE = 1.3, LOW = 70;
    private static final int[] TOPS = {100, 150, 350};
    private static final int HEAT = 0xF03028, ICE = 0x7FD8EC, COPPER = 0xF09058;
    /** How much the lines tremble, only for the looks: in K while nothing happens, by how much more with all the current it can carry, and as a part of the current. */
    private static final double TREMBLE = 1.4, EXCITED = 8, RIPPLE = 0.2;
    /** What is left of the excitement at the next sample. */
    private static final double CALMING = 0.93;

    private final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.LIQUID_NITROGEN));
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    private ElectricNetwork cable; // of the last tick
    private double kelvin = Cooling.ROOM, peak, excited; // peak is the most it carried in a tick since the last sample
    /** The last {@link Panel#SAMPLES} samples in K and in J a tick, the oldest one at next. */
    private final double[] kelvins = new double[Panel.SAMPLES], limits = new double[Panel.SAMPLES], loads = new double[Panel.SAMPLES];
    private int next;

    public CryostatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYOSTAT.get(), pos, state);
        Arrays.fill(this.kelvins, Cooling.ROOM);
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long now = level.getGameTime();
        ElectricNetwork cable = ElectricNetworks.at(level, this.worldPosition);
        if (cable == null || cable.isTooLong()) {
            return;
        }
        if (cable != this.cable) { // somebody changed something, or it was just loaded
            this.cable = cable;
            cable.cooling().remember(now, this.kelvin);
        }
        this.peak = Math.max(this.peak, cable.flow());
        long time = now + (this.worldPosition.hashCode() & 0xFF);
        if (time % INTERVAL == 0) {
            cable.cooling().setAround(now, level.getBiome(this.worldPosition).is(ModTags.FRIGID) ? Cooling.FROST : Cooling.ROOM);
            int cost = cost(cable.size(), cable.cooling().kelvin(now));
            if (cost > 0 && this.tank.getFluidAmount() >= cost) {
                this.tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
                cable.cooling().cool(now, STEP);
                cable.showNitrogen();
            }
        }
        if (time % SAMPLE == 0) {
            this.kelvin = cable.cooling().kelvin(now);
            this.excited = Math.max(this.excited * CALMING, Math.min(1, this.peak / Cooling.MOST));
            double seen = this.kelvin + tremble(level) * (TREMBLE + EXCITED * this.excited);
            // but never to the wrong side of the line
            this.kelvins[this.next] = this.kelvin < Cooling.CRITICAL ? Math.min(seen, Cooling.CRITICAL - 0.5) : Math.max(seen, Cooling.CRITICAL);
            this.limits[this.next] = Cooling.limitAt(this.kelvins[this.next]);
            this.loads[this.next] = this.peak * (1 + tremble(level) * RIPPLE);
            this.next = (this.next + 1) % Panel.SAMPLES;
            this.peak = 0;
            level.blockEntityChanged(this.worldPosition);
        }
    }

    /** From -1 to 1. */
    private static double tremble(ServerLevel level) {
        return level.random.nextDouble() * 2 - 1;
    }

    /** The newest sample. */
    private double last(double[] samples) {
        return samples[Math.floorMod(this.next - 1, samples.length)];
    }

    /** In mB, to make so many blocks colder. */
    static int cost(int blocks, double kelvin) {
        return Mth.ceil(blocks * Math.min(MOST, (kelvin - Cooling.COLDEST) / SECOND) - 1e-6);
    }

    double kelvin() {
        return this.kelvin;
    }

    @Override
    public Component describe() {
        int blocks = this.cable == null ? 1 : this.cable.size();
        return Component.translatable("message.rttc.cryostat." + (this.cable != null && this.cable.isTooLong() ? "too_long" : this.kelvin < Cooling.CRITICAL ? "running"
                : this.tank.getFluidAmount() >= cost(blocks, this.kelvin) ? "cooling" : "empty"), blocks);
    }

    /** In A, with 1000 V. */
    private static int amperes(double joules) {
        return (int) Math.round(joules * 20 / Voltage.HIGH.volts);
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank);
        panel.graph(() -> {
            double highest = Arrays.stream(this.kelvins).max().orElseThrow();
            int top = Arrays.stream(TOPS).filter(t -> highest < t).findFirst().orElse(TOPS[TOPS.length - 1]);
            return new Panel.Lines(Component.literal(String.format(Locale.ROOT, "%.1f K", last(this.kelvins))),
                    Component.translatable("gui.rttc.panel.kelvin", (int) LOW, top, (int) Cooling.CRITICAL), (Cooling.CRITICAL - LOW) / (top - LOW),
                    List.of(line(HEAT, this.kelvins, LOW, top)));
        });
        panel.graph(() -> {
            int load = amperes(last(this.loads));
            return new Panel.Lines(Component.literal(load + " A"), Component.translatable("gui.rttc.panel.current", load, amperes(last(this.limits))), -1,
                    List.of(line(ICE, this.limits, 0, Cooling.MOST * ROOM_ABOVE), line(COPPER, this.loads, 0, Cooling.MOST * ROOM_ABOVE)));
        });
    }

    /** From the oldest to the newest one, from 0 to 1. */
    private Panel.Line line(int color, double[] samples, double low, double high) {
        double[] line = new double[samples.length];
        for (int i = 0; i < line.length; i++) {
            line[i] = (samples[(this.next + i) % line.length] - low) / (high - low);
        }
        return new Panel.Line(color, line);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putDouble("kelvin", this.kelvin);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.kelvin = tag.contains("kelvin") ? tag.getDouble("kelvin") : Cooling.ROOM;
    }
}
