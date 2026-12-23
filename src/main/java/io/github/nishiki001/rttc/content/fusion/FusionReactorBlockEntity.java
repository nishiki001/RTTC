package io.github.nishiki001.rttc.content.fusion;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTriggers;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Melts deuterium together with what it breeds out of lithium. First it needs a lot of power in a short time, through its terminals, because the plasma cools down
 * all the while. Once that is hot enough it burns by itself, and the same terminals give out what it makes. It can't explode: whatever is missing, the plasma
 * just goes out.
 */
public class FusionReactorBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, TerminalOwner, Described, Reading.Source {
    public enum Phase { OFF, HEATING, BURNING }

    public static final int WATTS = 4_000_000;
    /** In J: what it holds for the cables, and how much heat it needs. A large lightning tower with coils of gold brings enough. */
    public static final double CAPACITY = 20_000_000, IGNITION = 8_000_000;
    /** In J a tick, through superconducting cables: the most a strike brings, and somewhat more than it makes. Without a limit it would overload its own cable. */
    private static final double MOST_IN = 600_000, MOST_OUT = 300_000;
    /** What is left of the heat after a second. */
    private static final double KEEPS = 0.95;
    /** In mB a second, and how many seconds a lithium lasts. */
    public static final int NITROGEN = 20, DEUTERIUM = 10, HELIUM = 2, LITHIUM_SECONDS = 60;
    /** The part of its fuel that it needs to stay hot while nobody takes the power. */
    private static final double IDLE = 0.1;
    /** In seconds, then it gives up heating. */
    static final int PATIENCE = 60;
    /** How often it looks for new hatches while it is off, in ticks. */
    private static final int LOOK = 100;
    private static final int SECOND = 20, SAMPLE = 5;
    /** In million degrees. */
    private static final double HOT_ENOUGH = 100, BURNS = 150, IDLES = 115, SCALE = 200, TREMBLE = 4;
    private static final int PINK = 0xF070D8;

    public final FluidTank deuterium = new SavedTank(this, 16 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.DEUTERIUM));
    public final FluidTank nitrogen = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.LIQUID_NITROGEN));
    /** What has no room escapes. */
    public final FluidTank helium = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.HELIUM));
    public final InputSlot lithium = new InputSlot(this, stack -> stack.is(ModItems.LITHIUM));
    /** With room to spare: a terminal without a cable keeps its part of the room free, and the rest must be enough. */
    final EnergyStore heat = new EnergyStore(1.1 * IGNITION, Double.MAX_VALUE);
    private final IFluidHandler gases = new Gases();
    private final MultiblockWatch watch = new MultiblockWatch(FusionReactorBlock.PATTERN, this::findHatches);

    private Phase phase = Phase.OFF;
    /** Why it went out the last time, or empty. */
    private String wentOut = "";
    private boolean whole, wanted = true; // wanted: somebody takes the power
    private int terminals, patience;
    /** What is left of the last lithium, from 0 to 1. */
    private double breeding;
    private double temperature;
    private final double[] temperatures = new double[Panel.SAMPLES];
    private int next, shown;

    public FusionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUSION_REACTOR.get(), pos, state, new EnergyStore(CAPACITY, Double.MAX_VALUE));
    }

    private Direction facing() {
        return getBlockState().getValue(FusionReactorBlock.FACING);
    }

    public Phase phase() {
        return this.phase;
    }

    /** From 0 to 1, for the glow. */
    public float glow() {
        return this.phase == Phase.BURNING ? this.wanted ? 1 : 0.6F : this.phase == Phase.HEATING ? (float) (this.heat.energy() / IGNITION) * 0.5F : 0;
    }

    private void findHatches() {
        this.terminals = 0;
        ServerLevel level = (ServerLevel) this.level;
        FusionReactorBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
        if (this.phase == Phase.OFF && this.energy.energy() <= 0) {
            this.whole = false;
            if (time % LOOK == 0) {
                this.watch.now(level, this.worldPosition, facing());
            }
            if (time % SAMPLE == 0 && this.temperature > 0) {
                sample(level);
            }
            return;
        }
        MultiblockPattern.Status status = this.watch.whileRunning(level, this.worldPosition, facing());
        this.whole = status == MultiblockPattern.Status.FORMED;
        if (!this.whole) {
            if (status == MultiblockPattern.Status.INCOMPLETE && this.phase != Phase.OFF) {
                goOut("broken");
            }
            return; // while some of it isn't loaded everything stands still
        }
        if (this.phase == Phase.HEATING && this.heat.energy() >= IGNITION) {
            ignite(level);
        }
        if (this.phase == Phase.BURNING) {
            this.wanted = this.energy.needsMore(this.wanted);
            if (this.wanted) {
                this.energy.add(WATTS / 20.0);
            }
            level.blockEntityChanged(this.worldPosition);
        }
        if (time % SECOND == 0 && this.phase != Phase.OFF) {
            second(level);
        }
        if (time % SAMPLE == 0) {
            sample(level);
        }
    }

    private void second(ServerLevel level) {
        boolean burns = this.phase == Phase.BURNING;
        double part = this.wanted ? 1 : IDLE;
        int fuel = burns ? (int) (DEUTERIUM * part) : 0;
        if (this.nitrogen.getFluidAmount() < NITROGEN) {
            goOut("no_nitrogen");
            return;
        }
        if (this.deuterium.getFluidAmount() < fuel) {
            goOut("no_deuterium");
            return;
        }
        this.nitrogen.drain(NITROGEN, IFluidHandler.FluidAction.EXECUTE);
        if (!burns) {
            this.heat.set(this.heat.energy() * KEEPS);
            if (--this.patience <= 0) {
                goOut("too_weak");
            }
            return;
        }
        this.breeding -= part / LITHIUM_SECONDS;
        if (this.breeding <= 0) {
            if (this.lithium.stack().isEmpty()) {
                goOut("no_lithium");
                return;
            }
            this.lithium.use(1);
            this.breeding += 1;
        }
        this.deuterium.drain(fuel, IFluidHandler.FluidAction.EXECUTE);
        if (this.wanted) {
            this.helium.fill(new FluidStack(ModFluids.HELIUM, HELIUM), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void sample(ServerLevel level) {
        double goal = switch (this.phase) {
            case OFF -> 0;
            case HEATING -> this.heat.energy() / IGNITION * HOT_ENOUGH;
            case BURNING -> this.wanted ? BURNS : IDLES;
        };
        this.temperature += (goal - this.temperature) * (this.phase == Phase.HEATING ? 1 : 0.15);
        if (goal == 0 && this.temperature < 0.5) {
            this.temperature = 0;
        }
        this.temperatures[this.next] = Math.max(0, this.temperature + (this.temperature > TREMBLE ? (level.random.nextDouble() * 2 - 1) * TREMBLE : 0));
        this.next = (this.next + 1) % Panel.SAMPLES;
        int look = this.phase.ordinal() * 100 + (int) (glow() * 20);
        if (look != this.shown) {
            this.shown = look;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** The terminals have to know, because it now takes or gives. */
    private void setPhase(Phase phase) {
        this.phase = phase;
        findHatches();
        this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(FusionReactorBlock.LIT, phase == Phase.BURNING));
        setChanged();
    }

    /** The button. */
    void startOrStop() {
        if (this.phase != Phase.OFF) {
            goOut("");
            return;
        }
        this.whole = this.watch.now(this.level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        this.wentOut = "";
        if (problem() == null) {
            this.heat.set(0);
            this.patience = PATIENCE;
            this.wanted = true;
            setPhase(Phase.HEATING);
        }
    }

    private void ignite(ServerLevel level) {
        this.heat.set(0);
        setPhase(Phase.BURNING);
        BlockPos middle = this.worldPosition.relative(facing().getOpposite(), FusionReactorBlock.RADIUS + 2);
        level.playSound(null, middle, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 4, 0.6F);
        level.playSound(null, middle, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 2, 1.4F);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(middle).inflate(32))) {
            ModTriggers.FUSION.get().trigger(player);
        }
    }

    private void goOut(String why) {
        this.wentOut = why;
        this.heat.set(0);
        setPhase(Phase.OFF);
        this.level.playSound(null, this.worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2, 0.6F);
    }

    /** What it lacks to start, or null. */
    @Nullable
    private String problem() {
        return FusionReactorBlock.PATTERN.status(this.level, this.worldPosition, facing()) != MultiblockPattern.Status.FORMED ? "incomplete" : this.terminals == 0 ? "no_terminal"
                : this.nitrogen.getFluidAmount() < NITROGEN * PATIENCE ? "needs_nitrogen" : this.deuterium.getFluidAmount() < FluidType.BUCKET_VOLUME ? "needs_deuterium"
                : this.lithium.stack().isEmpty() && this.breeding <= 0 ? "needs_lithium" : null;
    }

    @Override
    public Component describe() {
        if (this.phase == Phase.HEATING) {
            return Component.translatable("message.rttc.fusion_reactor.heating", (int) this.temperature, (int) HOT_ENOUGH);
        }
        if (this.phase == Phase.BURNING) {
            return Component.translatable("message.rttc.fusion_reactor." + (!this.whole ? "waiting" : this.wanted ? "burning" : "idle"), WATTS / 1_000_000);
        }
        String problem = this.wentOut.isEmpty() ? problem() : this.wentOut;
        return Component.translatable("message.rttc.fusion_reactor." + (problem == null ? "ready" : problem));
    }

    @Override
    public Reading reading() {
        return Reading.of("energy", this.energy.energy() / 1000, CAPACITY / 1000);
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return !this.whole || isRemoved() ? null : this.phase == Phase.HEATING ? this.heat : this.energy;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return this.phase == Phase.HEATING ? ElectricPort.Role.MACHINE : ElectricPort.Role.SOURCE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return this.phase == Phase.HEATING ? MOST_IN : MOST_OUT;
    }

    private boolean isHatch(BlockPos pos) {
        return pos.getY() == this.worldPosition.getY() && FusionReactorBlock.PATTERN.isWall(this.worldPosition, facing(), pos);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.gases : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.lithium : null;
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.deuterium).tank(this.nitrogen).tank(this.helium).in(this.lithium, 0);
        panel.graph(() -> {
            double[] line = new double[Panel.SAMPLES];
            for (int i = 0; i < line.length; i++) {
                line[i] = Mth.clamp(this.temperatures[(this.next + i) % line.length] / SCALE, 0, 1);
            }
            int now = (int) this.temperatures[Math.floorMod(this.next - 1, line.length)];
            return new Panel.Lines(Component.literal(String.format(Locale.ROOT, "%d M°C", now)), Component.translatable("gui.rttc.panel.plasma", now, (int) HOT_ENOUGH), HOT_ENOUGH / SCALE,
                    List.of(new Panel.Line(PINK, line)));
        });
        panel.button(() -> Component.translatable("gui.rttc.fusion_reactor." + (this.phase == Phase.OFF ? "start" : "stop")), player -> startOrStop());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLook(tag);
        tag.putString("went_out", this.wentOut);
        tag.putInt("patience", this.patience);
        tag.putDouble("breeding", this.breeding);
        tag.putDouble("temperature", this.temperature);
        tag.put("deuterium", this.deuterium.writeToNBT(registries, new CompoundTag()));
        tag.put("nitrogen", this.nitrogen.writeToNBT(registries, new CompoundTag()));
        tag.put("helium", this.helium.writeToNBT(registries, new CompoundTag()));
        tag.put("lithium", this.lithium.serializeNBT(registries));
    }

    /** What a client can see. */
    private void saveLook(CompoundTag tag) {
        tag.putByte("phase", (byte) this.phase.ordinal());
        tag.putBoolean("wanted", this.wanted);
        tag.putDouble("heat", this.heat.energy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.phase = Phase.values()[Mth.clamp(tag.getByte("phase"), 0, Phase.values().length - 1)];
        this.wanted = tag.getBoolean("wanted");
        this.heat.set(tag.getDouble("heat"));
        this.wentOut = tag.getString("went_out");
        this.patience = tag.getInt("patience");
        this.breeding = tag.getDouble("breeding");
        this.temperature = tag.getDouble("temperature");
        this.deuterium.readFromNBT(registries, tag.getCompound("deuterium"));
        this.nitrogen.readFromNBT(registries, tag.getCompound("nitrogen"));
        this.helium.readFromNBT(registries, tag.getCompound("helium"));
        if (tag.contains("lithium")) {
            this.lithium.deserializeNBT(registries, tag.getCompound("lithium"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveLook(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Fuel and cold go in through every fluid hatch, helium comes out when somebody pulls. It never pushes, or helium would get into the pipes for the fuel. */
    private final class Gases implements IFluidHandler {
        private final List<FluidTank> tanks = List.of(FusionReactorBlockEntity.this.deuterium, FusionReactorBlockEntity.this.nitrogen, FusionReactorBlockEntity.this.helium);

        @Override
        public int getTanks() {
            return this.tanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int slot) {
            return this.tanks.get(slot).getFluid();
        }

        @Override
        public int getTankCapacity(int slot) {
            return this.tanks.get(slot).getCapacity();
        }

        @Override
        public boolean isFluidValid(int slot, FluidStack stack) {
            return slot < 2 && this.tanks.get(slot).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return this.tanks.get(0).fill(resource, action) + this.tanks.get(1).fill(resource, action); // each takes only its own
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return this.tanks.get(2).drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return this.tanks.get(2).drain(maxDrain, action);
        }
    }
}
