package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A machine for the cable on its one side and a source for the other, with the same voltage. It counts what leaves it, and can stop after some of it. */
public class ElectricityMeterBlockEntity extends ElectricBlockEntity implements Described, Reading.Source {
    /** In J a tick: 100 kW. */
    private static final double RATE = 5000;
    static final double KILOWATT_HOUR = 3_600_000;
    /** In kWh; 0 is none. */
    private static final int[] LIMITS = {0, 1, 5, 10, 50, 100, 500};
    private static final int SAMPLE = 100, GREEN = 0x48C850;
    /** In W: the graph is never lower than that, or a single lamp would look like a lot. */
    private static final int LOWEST_TOP = 100;

    private final StorePort in = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true) {
        /** Always that of the cable, so it never gets too much. */
        @Override
        public Voltage voltage() {
            ElectricNetwork cable = cable(inSide());
            return cable == null ? Voltage.LOW : cable.voltage();
        }
    };
    private final StorePort out = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true) {
        @Override
        public Voltage voltage() {
            return ElectricityMeterBlockEntity.this.voltage;
        }

        @Override
        public double available() {
            return ElectricityMeterBlockEntity.this.problem == null ? Math.min(super.available(), left()) : 0;
        }

        /** Nothing: with more volts behind it than before it, it just gives nothing. */
        @Override
        public void overvoltage() {}

        @Override
        public void take(double joules) {
            super.take(joules);
            ElectricityMeterBlockEntity.this.counted += joules;
            ElectricityMeterBlockEntity.this.sampled += joules;
        }
    };
    private final Outlets outlets = new Outlets(this);
    private Voltage voltage = Voltage.LOW;
    private double counted;
    private int limit;
    /** The day it began to count, or -1 before it knows. */
    private long since = -1;
    /** Why it lets nothing through: the same cable at both sides, so that the power would only go around, or more volts behind it. Otherwise null. */
    @Nullable
    private String problem;
    /** In W, each over some seconds, and what comes next. Not saved. */
    private final double[] samples = new double[Panel.SAMPLES];
    private int next;
    private double sampled;

    public ElectricityMeterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRICITY_METER.get(), pos, state, new EnergyStore(RATE * 2, RATE));
    }

    private Direction inSide() {
        return getBlockState().getValue(FacingElectricBlock.FACING).getClockWise();
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        return side == inSide() ? this.in : side == inSide().getOpposite() ? this.out : null;
    }

    @Nullable
    private ElectricNetwork cable(Direction side) {
        return ElectricNetworks.at((ServerLevel) this.level, this.worldPosition.relative(side));
    }

    /** In J, until it stops. */
    private double left() {
        return this.limit == 0 ? Double.MAX_VALUE : Math.max(0, this.limit * KILOWATT_HOUR - this.counted);
    }

    @Override
    public void serverTick() {
        long now = this.level.getGameTime();
        if (this.since < 0) {
            this.since = day();
        }
        lookAtCables();
        this.energy.setOpen(this.problem == null && left() > 0);
        this.outlets.run();
        if (now % SAMPLE == 0) {
            this.samples[this.next] = this.sampled * 20 / SAMPLE;
            this.next = (this.next + 1) % this.samples.length;
            this.sampled = 0;
        }
    }

    /** Every tick, since a change of the voltage must not wait. Both are only looked up. */
    private void lookAtCables() {
        ElectricNetwork from = cable(inSide()), to = cable(inSide().getOpposite());
        Voltage voltage = from == null || from == to ? Voltage.LOW : from.voltage();
        if (voltage != this.voltage) {
            this.voltage = voltage;
            setChanged();
            this.level.invalidateCapabilities(this.worldPosition); // the cable behind it asks again
        }
        this.problem = from != null && from == to ? "bypassed" : to != null && to.voltage().compareTo(voltage) > 0 ? "voltage" : null;
    }

    private long day() {
        return this.level.getDayTime() / Level.TICKS_PER_DAY + 1;
    }

    void reset() {
        this.counted = 0;
        this.since = day();
        setChanged();
    }

    void nextLimit() {
        int i = 0;
        while (i < LIMITS.length && LIMITS[i] != this.limit) {
            i++;
        }
        this.limit = LIMITS[(i + 1) % LIMITS.length];
        setChanged();
    }

    /** In J. */
    double counted() {
        return this.counted;
    }

    private String kilowattHours() {
        return String.format(Locale.ROOT, "%.2f", this.counted / KILOWATT_HOUR);
    }

    private int watts() {
        return this.in.received();
    }

    @Override
    public Component describe() {
        return this.problem != null ? Component.translatable("message.rttc.electricity_meter." + this.problem)
                : left() <= 0 ? Component.translatable("message.rttc.electricity_meter.stopped", kilowattHours())
                : Component.translatable("message.rttc.electricity_meter.counting", kilowattHours(), Math.max(1, this.since), watts());
    }

    /** How much of the limit is used, or without one, how much of the next kWh, like the wheel in a real one. */
    @Override
    public Reading reading() {
        double kilowattHours = this.counted / KILOWATT_HOUR;
        return new Reading(this.limit == 0 ? kilowattHours % 1 : Math.min(1, kilowattHours / this.limit), kilowattHours() + " kWh", describe());
    }

    @Override
    public void panel(Panel panel) {
        panel.graph(() -> {
            double highest = Math.max(LOWEST_TOP, Arrays.stream(this.samples).max().orElseThrow() * 1.1);
            double[] line = new double[this.samples.length];
            for (int i = 0; i < line.length; i++) {
                line[i] = this.samples[(this.next + i) % line.length] / highest;
            }
            return new Panel.Lines(Component.literal(watts() + " W"), Component.translatable("gui.rttc.electricity_meter.graph", SAMPLE / 20 * Panel.SAMPLES / 60, (int) highest), -1,
                    List.of(new Panel.Line(GREEN, line)));
        });
        panel.button(() -> this.limit == 0 ? Component.translatable("gui.rttc.electricity_meter.no_limit") : Component.translatable("gui.rttc.electricity_meter.limit", this.limit),
                player -> nextLimit());
        panel.button("gui.rttc.electricity_meter.reset", player -> reset());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("counted", this.counted);
        tag.putInt("limit", this.limit);
        tag.putLong("since", this.since);
        tag.putBoolean("high", this.voltage == Voltage.HIGH);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.counted = tag.getDouble("counted");
        this.limit = tag.getInt("limit");
        this.since = tag.contains("since") ? tag.getLong("since") : -1;
        this.voltage = tag.getBoolean("high") ? Voltage.HIGH : Voltage.LOW;
    }
}
