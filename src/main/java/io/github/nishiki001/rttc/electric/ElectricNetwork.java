package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.content.electric.PowerPoleBlock;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.network.BlockNetwork;
import io.github.nishiki001.rttc.rope.RopeEnd;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

/**
 * Connected cables. Once a tick the sources next to them feed the machines, storages help out if that isn't enough, and what is left goes into
 * the storages. If it still isn't enough, every machine gets the same part of what it wants. The cables hold nothing. What gets lost on the way
 * depends on the voltage and on how far it is, by cable, from the sources that send it.
 */
public final class ElectricNetwork extends BlockNetwork {
    private record End(int part, BlockCapabilityCache<ElectricPort, Direction> port) {}

    private final List<End> ends = new ArrayList<>();
    private int found;

    /** From here on known once {@link #resolve} has asked the machines, which is again when one of them comes or goes. */
    private boolean resolved;
    private Voltage voltage = Voltage.LOW;
    private Group sources, storages, machines;
    private double[][] sourceToMachine, storageToMachine, sourceToStorage;

    private long ranAt = -1, flowedAt = -100;
    private double flow;
    /** Only superconducting cables have it. */
    @Nullable
    private Cooling cooling;
    private double used, missing, lost, spare;

    /** Ports of one role, the cables each of them touches, and what they give or want in this tick; arrives is only used in {@link #send}. */
    private record Group(List<ElectricPort> ports, List<IntList> parts, double[] joules, double[] arrives) {
        static Group of(Map<ElectricPort, IntList> all, ElectricPort.Role role) {
            List<ElectricPort> ports = all.keySet().stream().filter(p -> p.role() == role).toList();
            return new Group(ports, ports.stream().map(all::get).toList(), new double[ports.size()], new double[ports.size()]);
        }

        double sum() {
            double sum = 0;
            for (double joules : this.joules) {
                sum += joules;
            }
            return sum;
        }

        double ask(boolean available) {
            double sum = 0;
            for (int i = 0; i < this.joules.length; i++) {
                ElectricPort port = this.ports.get(i);
                sum += this.joules[i] = Math.max(0, available ? port.available() : port.wanted());
            }
            return sum;
        }
    }

    ElectricNetwork(ElectricNetworks owner, ServerLevel level) {
        super(owner, level);
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return PipeShapeBlock.isConnected(part, side) && ((CableBlock) part.getBlock()).carries(part);
    }

    /** Along the wires in the air. A wire that only one of its ends knows is no wire any more. */
    @Override
    protected List<BlockPos> farParts(BlockPos pos, BlockState part) {
        if (!(part.getBlock() instanceof PowerPoleBlock) || !(this.level.getBlockEntity(pos) instanceof RopeEnd pole)) {
            return List.of();
        }
        return pole.others().stream().filter(other -> loadedState(other) == null || this.level.getBlockEntity(other) instanceof RopeEnd end && end.leadsTo(pos)).toList();
    }

    @Override
    protected void found(BlockPos pos, BlockState part) {
        this.found++;
        if (this.cooling == null && ((CableBlock) part.getBlock()).ports == ElectricPort.SUPERCONDUCTING) {
            this.cooling = new Cooling();
        }
    }

    @Override
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {
        this.ends.add(new End(this.found - 1, BlockCapabilityCache.create(((CableBlock) part.getBlock()).ports, this.level, pos.relative(side), side.getOpposite(),
                this::isCurrent, () -> this.resolved = false)));
    }

    private void resolve() {
        this.resolved = true;
        Map<ElectricPort, IntList> ports = new IdentityHashMap<>();
        for (End end : this.ends) {
            ElectricPort port = end.port.getCapability();
            if (port != null) {
                ports.computeIfAbsent(port, p -> new IntArrayList()).add(end.part);
            }
        }
        this.sources = Group.of(ports, ElectricPort.Role.SOURCE);
        this.storages = Group.of(ports, ElectricPort.Role.STORAGE);
        this.voltage = Voltage.LOW;
        ports.keySet().stream().filter(p -> p.role() != ElectricPort.Role.MACHINE && p.voltage().compareTo(this.voltage) > 0).forEach(p -> this.voltage = p.voltage());
        ports.keySet().removeIf(p -> p.voltage().compareTo(this.voltage) > 0); // machines for more volts do nothing
        this.machines = Group.of(ports, ElectricPort.Role.MACHINE);
        Next[] next = nextParts();
        this.sourceToMachine = losses(next, this.sources, this.machines);
        this.storageToMachine = losses(next, this.storages, this.machines);
        this.sourceToStorage = losses(next, this.sources, this.storages);
    }

    /** For a part: the parts it is connected with, and how far they are, in blocks of cable. */
    private record Next(int[] parts, double[] steps) {}

    private Next[] nextParts() {
        Long2IntMap index = new Long2IntOpenHashMap(this.parts.size());
        index.defaultReturnValue(-1);
        for (int i = 0; i < this.parts.size(); i++) {
            index.put(this.parts.getLong(i), i);
        }
        Next[] next = new Next[this.parts.size()];
        for (int i = 0; i < next.length; i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            BlockState state = loadedState(pos);
            IntList parts = new IntArrayList();
            DoubleList steps = new DoubleArrayList();
            for (Direction side : Direction.values()) {
                int part = state != null && connects(state, side) ? index.get(pos.relative(side).asLong()) : -1;
                if (part >= 0) {
                    parts.add(part);
                    steps.add(1);
                }
            }
            for (BlockPos other : state == null ? List.<BlockPos>of() : farParts(pos, state)) {
                int part = index.get(other.asLong());
                if (part >= 0) {
                    parts.add(part);
                    steps.add(Math.sqrt(other.distSqr(pos)));
                }
            }
            next[i] = new Next(parts.toIntArray(), steps.toDoubleArray());
        }
        return next;
    }

    /** The part that gets lost between each of these and each of those. */
    private double[][] losses(Next[] next, Group from, Group to) {
        double[][] losses = new double[from.ports.size()][to.ports.size()];
        for (int f = 0; f < losses.length && losses[f].length > 0; f++) {
            double[] steps = new double[next.length]; // from the nearest cable that this one touches
            Arrays.fill(steps, Double.MAX_VALUE);
            IntList queue = new IntArrayList();
            for (int part : from.parts.get(f)) {
                steps[part] = 1;
                queue.add(part);
            }
            for (int i = 0; i < queue.size(); i++) {
                Next there = next[queue.getInt(i)];
                for (int n = 0; n < there.parts.length; n++) {
                    double way = steps[queue.getInt(i)] + there.steps[n];
                    if (way < steps[there.parts[n]]) { // a longer wire can still be the shorter way, then it is looked at again
                        steps[there.parts[n]] = way;
                        queue.add(there.parts[n]);
                    }
                }
            }
            for (int t = 0; t < losses[f].length; t++) {
                losses[f][t] = Math.min(1, to.parts.get(t).intStream().mapToDouble(p -> steps[p]).min().orElse(0) * (this.cooling != null ? 0 : this.voltage.loss));
            }
        }
        return losses;
    }

    /** What happens in a tick. Sources and storages call it; only the first call counts. */
    public void run() {
        long now = this.level.getGameTime();
        if (now == this.ranAt || isTooLong() || !isValid() || isWarm()) {
            return;
        }
        this.ranAt = now;
        if (!this.resolved) {
            resolve();
            Predicate<ElectricPort> weak = p -> p.voltage().compareTo(this.voltage) < 0;
            List<ElectricPort> broken = List.of(this.sources, this.storages, this.machines).stream().flatMap(g -> g.ports.stream()).filter(weak).toList();
            if (!broken.isEmpty()) {
                broken.forEach(ElectricPort::overvoltage);
                return;
            }
        }
        this.lost = 0;
        this.spare = this.sources.ask(true);
        double given = this.spare;
        double wanted = this.machines.ask(false);
        if (this.cooling != null && Math.max(Math.min(given, wanted + this.storages.ask(false)), Math.min(wanted, given + this.storages.ask(true))) > this.cooling.limit(now)) {
            this.cooling.quench(now);
            this.used = this.spare = this.missing = this.flow = 0;
            return;
        }
        this.used = wanted > 0 ? send(this.sources, this.machines, this.sourceToMachine) : 0;
        this.spare -= this.used;
        if (wanted > 0 && !this.storages.ports.isEmpty()) {
            this.storages.ask(true);
            this.used += send(this.storages, this.machines, this.storageToMachine);
        }
        this.missing = this.machines.sum();
        if (this.spare > 0 && this.storages.ask(false) > 0) {
            this.spare -= send(this.sources, this.storages, this.sourceToStorage);
        }
        this.flow = Math.max(this.used, given - this.spare);
        if (this.cooling != null) {
            this.cooling.carried(this.flow);
        }
        if (this.used > 0) {
            this.flowedAt = now;
        }
    }

    /** Everybody gives and gets the same part of what they could. Returns how much was given; what is left stays in the groups. */
    private double send(Group from, Group to, double[][] losses) {
        double available = from.sum(), needed = 0;
        if (available <= 1e-9) {
            return 0;
        }
        double[] arrives = to.arrives; // of each joule sent there
        for (int t = 0; t < arrives.length; t++) {
            arrives[t] = 0;
            for (int f = 0; f < from.joules.length; f++) {
                arrives[t] += from.joules[f] / available * (1 - losses[f][t]);
            }
            needed += arrives[t] > 0.001 ? to.joules[t] / arrives[t] : 0;
        }
        if (needed <= 1e-9) {
            return 0;
        }
        double part = Math.min(1, available / needed);
        for (int t = 0; t < arrives.length; t++) {
            if (arrives[t] > 0.001 && to.joules[t] > 0) {
                double got = to.joules[t] * part, gone = got / arrives[t] - got;
                to.ports.get(t).give(got, gone);
                to.joules[t] -= got;
                this.lost += gone;
            }
        }
        double given = needed * part;
        for (int f = 0; f < from.joules.length; f++) {
            double own = from.joules[f] / available * given;
            from.ports.get(f).take(own);
            from.joules[f] -= own;
        }
        return given;
    }

    @Nullable
    public Cooling cooling() {
        return this.cooling;
    }

    /** A cryostat has cooled it: its pieces fill with nitrogen, as many of them at a time as are not. */
    public void showNitrogen() {
        for (int i = 0; i < this.parts.size() && !isWarm(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            if (loadedState(pos) instanceof BlockState state && state.getBlock() instanceof SuperconductingCableBlock cable) {
                cable.fill(this.level, pos, state);
            }
        }
    }

    boolean isWarm() {
        return this.cooling != null && this.cooling.kelvin(this.level.getGameTime()) >= Cooling.CRITICAL;
    }

    /** How much went through it in this tick or the last one, in J. */
    public double flow() {
        return this.level.getGameTime() - this.ranAt <= 1 ? this.flow : 0;
    }

    /** Whether it has to be found again. */
    boolean isGone() {
        return !isCurrent();
    }

    /** Whether something is using power, so that it is better not to touch it. */
    public boolean isLive() {
        return this.level.getGameTime() - this.flowedAt <= 20;
    }

    public Voltage voltage() {
        return this.voltage;
    }

    /** How much of what the sources make is used, from 0 to 1. */
    public double load() {
        double made = this.used + this.spare;
        return this.level.getGameTime() - this.ranAt > 1 || made <= 0 && this.missing <= 0.01 ? 0 : this.missing > 0.01 ? 1 : this.used / made;
    }

    /** For the player. */
    public Component describe() {
        if (isTooLong()) {
            return Component.translatable("message.rttc.electric.too_long", MAX_PARTS);
        }
        if (isWarm()) {
            return Component.translatable("message.rttc.electric.warm", (int) this.cooling.kelvin(this.level.getGameTime()));
        }
        if (this.level.getGameTime() - this.ranAt > 1 || this.sources.ports.isEmpty() && this.storages.ports.isEmpty()) {
            return Component.translatable("message.rttc.electric.dead");
        }
        return Component.translatable(this.missing > 0.01 ? "message.rttc.electric.short" : "message.rttc.electric.running", this.voltage.volts, watts(this.used),
                watts(this.lost), watts(this.missing > 0.01 ? this.missing : this.spare));
    }

    private static int watts(double joules) {
        return (int) Math.round(joules * 20);
    }
}
