package io.github.nishiki001.rttc.content.moon;

import java.util.EnumMap;
import java.util.Map;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModTriggers;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Builds the rocket, loads it, counts down and waits until it comes home. The flight is only a phase and the time it began: there is no
 * entity that could get lost, and it goes on while nobody is near.
 */
public class MissionControlBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, Described, Reading.Source {
    /** In ticks; 0 lasts until something happens, or as long as the {@link Planet} is far. */
    public enum Phase {
        ON_THE_PAD(0), COUNTDOWN(200), RISING(200), AWAY(0), LANDING(200);

        final int ticks;

        Phase(int ticks) {
            this.ticks = ticks;
        }
    }

    /** Small rocket defaults, in mB and joules. */
    public static final int FUEL = Rocket.SMALL.fuel, ENERGY = Rocket.SMALL.energy;
    private static final int INTERVAL = 20;
    /** Blocks a tick, each tick. */
    private static final double FASTER = 0.012;
    /** How far away one hears it, sees its smoke and is told about it. */
    private static final int NEAR = 24, FAR = 256, LOUD = 8;
    private static final float HOT = 8;

    private final MultiblockSizes sizes = new MultiblockSizes(MissionControlBlock.SIZES);
    private Rocket rocket = Rocket.SMALL;
    private boolean looked;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true) {
        @Override
        protected double rate() {
            return rocket.watts / 20.0;
        }
    };
    public final FluidTank tank = new SavedTank(this, Rocket.SMALL.fuel, fluid -> fluid.is(ModFluids.ROCKET_FUEL.source));
    public final FluidTank oxygen = new SavedTank(this, Rocket.SMALL.oxygen, fluid -> fluid.is(ModFluids.OXYGEN));
    private int[] delivered = new int[Rocket.SMALL.needs.size()];
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(Rocket.CARGO + FreightHolds.SIZE, ItemStack.EMPTY);
    private Phase phase = Phase.ON_THE_PAD;
    private long since;
    private int flights;
    private Planet destination = Planet.MOON;
    /** Where it brings travellers on each planet. */
    private final Map<Planet, BlockPos> capsules = new EnumMap<>(Planet.class);

    /** Fill-only view over the fuel tank, and the oxygen tank when this rocket has one. */
    private final IFluidHandler inlet = new IFluidHandler() {
        @Override
        public int getTanks() {
            return rocket.oxygen > 0 ? 2 : 1;
        }

        @Override
        public FluidStack getFluidInTank(int slot) {
            return slot == 0 ? tank.getFluid() : oxygen.getFluid();
        }

        @Override
        public int getTankCapacity(int slot) {
            return slot == 0 ? tank.getCapacity() : oxygen.getCapacity();
        }

        @Override
        public boolean isFluidValid(int slot, FluidStack fluid) {
            return slot == 0 ? tank.isFluidValid(fluid)
                    : oxygen.getCapacity() > 0 && oxygen.isFluidValid(fluid);
        }

        @Override
        public int fill(FluidStack fluid, FluidAction action) {
            if (tank.isFluidValid(fluid)) {
                return tank.fill(fluid, action);
            }
            if (oxygen.getCapacity() > 0 && oxygen.isFluidValid(fluid)) {
                return oxygen.fill(fluid, action);
            }
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack fluid, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    /** A slot for each thing it needs, which only goes in, and then what the rocket brought, which only comes out. */
    public final IItemHandler items = new IItemHandler() {
        @Override
        public int getSlots() {
            return rocket.needs.size() + cargo.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            int needs = rocket.needs.size();
            if (slot < 0 || slot >= needs + cargo.size()) {
                return ItemStack.EMPTY;
            }
            return slot >= needs ? cargo.get(slot - needs)
                    : delivered[slot] == 0 ? ItemStack.EMPTY
                    : new ItemStack(rocket.needs.get(slot).item().get(), delivered[slot]);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            int taken = isItemValid(slot, stack) ? Math.min(stack.getCount(), missing(slot)) : 0;
            if (taken > 0 && !simulate) {
                delivered[slot] += taken;
                if (slot < rocket.parts) {
                    changed(); // one can see it grow
                    if (built() >= 1) {
                        awardBuilt();
                    }
                } else {
                    setChanged();
                }
            }
            return taken <= 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            int needs = rocket.needs.size();
            if (slot < needs || slot >= needs + cargo.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = cargo.get(slot - needs);
            if (simulate) {
                return stack.copyWithCount(Math.min(amount, stack.getCount()));
            }
            setChanged();
            return stack.split(amount);
        }

        @Override
        public int getSlotLimit(int slot) {
            int needs = rocket.needs.size();
            return slot >= 0 && slot < needs ? rocket.needs.get(slot).count() : Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot >= 0 && slot < rocket.needs.size()
                    && stack.is(rocket.needs.get(slot).item().get());
        }
    };

    public MissionControlBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MISSION_CONTROL.get(), pos, state, new EnergyStore(Rocket.SMALL.energy, Rocket.SMALL.watts / 20.0));
    }

    public Rocket rocket() {
        return this.rocket;
    }

    public Phase phase() {
        return this.phase;
    }

    IFluidHandler inlet() {
        return this.inlet;
    }

    private int missing(int slot) {
        return this.rocket.needs.get(slot).count() - this.delivered[slot];
    }

    /** How much of the rocket stands there, from 0 to 1. */
    public float built() {
        int have = 0, all = 0;
        for (int i = 0; i < this.rocket.parts; i++) {
            have += this.delivered[i];
            all += this.rocket.needs.get(i).count();
        }
        return have / (float) all;
    }

    /** How high the rocket is, or -1 if it can't be seen. It comes down as it went up. */
    public double height(float partialTick) {
        double ticks = this.level.getGameTime() - this.since + partialTick;
        return switch (this.phase) {
            case RISING -> FASTER * ticks * ticks / 2;
            case LANDING -> FASTER * Mth.square(Math.max(0, this.phase.ticks - ticks)) / 2;
            case AWAY -> -1;
            default -> 0;
        };
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (this.phase == Phase.ON_THE_PAD) {
            if (!this.looked || Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
                look();
                if (level.hasNeighborSignal(this.worldPosition)) {
                    launch(level);
                }
            }
            return;
        }
        long left = this.since + ticks() - level.getGameTime();
        if (left <= 0) {
            next(level);
        } else if (this.phase == Phase.COUNTDOWN && left % 20 == 0) {
            tell(level, Component.literal(Long.toString(left / 20)).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            sound(level, 0, SoundEvents.NOTE_BLOCK_BIT.value(), 2, left == 20 ? 1.6F : 0.8F);
        } else if (this.phase != Phase.COUNTDOWN && this.phase != Phase.AWAY) {
            burn(level);
        }
    }

    /** Checks which pad stands here while on the pad. While flying, the rocket never changes size. */
    void look() {
        this.looked = true;
        if (this.phase != Phase.ON_THE_PAD || !(this.level instanceof ServerLevel)) {
            return;
        }
        if (this.sizes.look(this.level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED) {
            Rocket found = Rocket.bySize(this.sizes.current());
            if (found != this.rocket) {
                switchTo(found);
            }
        }
    }

    /** Keeps overlapping items up to the new limit and drops the rest in front; trims fuel, oxygen and energy to fit. */
    private void switchTo(Rocket next) {
        int[] kept = new int[next.needs.size()];
        for (int i = 0; i < this.rocket.needs.size(); i++) {
            int count = this.delivered[i];
            if (count <= 0) {
                continue;
            }
            Item item = this.rocket.needs.get(i).item().get();
            int to = next.slotOf(item);
            int keep = to < 0 ? 0 : Math.min(count, next.needs.get(to).count());
            if (keep > 0) {
                kept[to] = keep;
            }
            if (count > keep) {
                dropInFront(item, count - keep);
            }
        }
        this.rocket = next;
        this.delivered = kept;
        if (!next.reaches(this.destination)) {
            this.destination = Planet.MOON;
        }
        resize();
        changed();
    }

    private void resize() {
        resizeTank(this.tank, this.rocket.fuel);
        resizeTank(this.oxygen, this.rocket.oxygen);
        this.energy.resize(this.rocket.energy);
    }

    private static void resizeTank(FluidTank tank, int capacity) {
        tank.setCapacity(capacity);
        if (tank.getFluidAmount() > capacity) {
            tank.drain(tank.getFluidAmount() - capacity, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void dropInFront(Item item, int count) {
        int max = item.getDefaultMaxStackSize();
        for (int left = count; left > 0; left -= max) {
            Block.popResourceFromFace(this.level, this.worldPosition, facing(), new ItemStack(item, Math.min(left, max)));
        }
    }

    void onOpen(Player player) {
        look();
        if (player instanceof ServerPlayer user && this.rocket.ordinal() > 0 && built() >= 1) {
            ModTriggers.MULTIBLOCK.get().trigger(user, ModBlocks.MISSION_CONTROL.get(), this.rocket.ordinal());
        }
    }

    private void awardBuilt() {
        if (this.rocket.ordinal() > 0 && this.level instanceof ServerLevel server) {
            for (ServerPlayer player : server.players()) {
                if (player.blockPosition().closerThan(this.worldPosition, NEAR)) {
                    ModTriggers.MULTIBLOCK.get().trigger(player, ModBlocks.MISSION_CONTROL.get(), this.rocket.ordinal());
                }
            }
        }
    }

    /** The button. Does nothing if something is missing; {@link #describe} says what. */
    void launch(ServerLevel level) {
        if (this.phase != Phase.ON_THE_PAD) {
            return;
        }
        look();
        if (problem() == null && isWhole(level) && seesSky(level)) {
            enter(Phase.COUNTDOWN);
        }
    }

    /** To the next planet that this rocket can reach. Only on the pad. */
    void choose() {
        if (this.phase != Phase.ON_THE_PAD) {
            return;
        }
        Planet[] all = Planet.values();
        do {
            this.destination = all[(this.destination.ordinal() + 1) % all.length];
        } while (!this.rocket.reaches(this.destination));
        changed();
    }

    Planet destination() {
        return this.destination;
    }

    /** During the countdown there are seats up to {@link Rocket#seats}. */
    boolean board(ServerLevel level, Player player) {
        if (this.phase != Phase.COUNTDOWN || player.isPassenger()) {
            return false;
        }
        BlockPos pad = pad();
        List<RocketSeat> seated = level.getEntitiesOfClass(RocketSeat.class, new AABB(pad.above()).inflate(2, 0, 2).expandTowards(0, 8, 0),
                seat -> seat.belongsTo(this.worldPosition) && seat.isVehicle());
        if (seated.size() >= this.rocket.seats) {
            player.displayClientMessage(Component.translatable("message.rttc.moon.full"), false);
            return false;
        }
        int slot = 0;
        while (slot < this.rocket.seats) {
            int candidate = slot;
            if (seated.stream().noneMatch(seat -> seat.seat() == candidate)) {
                break;
            }
            slot++;
        }
        RocketSeat seat = new RocketSeat(level, this.worldPosition, pad, facing(), this.rocket, slot);
        level.addFreshEntity(seat);
        return player.startRiding(seat, true);
    }

    @Nullable
    BlockPos capsule() {
        return this.capsules.get(this.destination);
    }

    void setCapsule(BlockPos capsule) {
        this.capsules.put(this.destination, capsule);
        setChanged();
    }

    private void next(ServerLevel level) {
        switch (this.phase) {
            case COUNTDOWN -> {
                MultiblockPattern.Status pad = this.sizes.pattern().status(level, this.worldPosition, facing());
                if (pad == MultiblockPattern.Status.UNLOADED) {
                    return; // nobody knows
                }
                boolean damaged = problem() != null || pad != MultiblockPattern.Status.FORMED;
                if (damaged || !seesSky(level)) {
                    enter(Phase.ON_THE_PAD);
                    tell(level, Component.translatable(damaged ? "message.rttc.moon.aborted" : "message.rttc.moon.roof"));
                    return;
                }
                for (int i = this.rocket.parts; i < this.rocket.needs.size(); i++) {
                    this.delivered[i] = 0;
                }
                this.tank.drain(this.rocket.fuel, IFluidHandler.FluidAction.EXECUTE);
                this.oxygen.drain(this.rocket.oxygen, IFluidHandler.FluidAction.EXECUTE);
                this.energy.set(0);
                sound(level, 0, SoundEvents.GENERIC_EXPLODE.value(), LOUD, 0.5F);
                follow(Phase.RISING);
            }
            case RISING -> follow(Phase.AWAY);
            case AWAY -> {
                follow(Phase.LANDING);
                tell(level, Component.translatable("message.rttc.moon.back"));
            }
            default -> {
                this.cargo.clear();
                List<ItemStack> brought = this.rocket.cargo(this.destination, level.random, this.destination == Planet.MOON && this.flights++ == 0);
                brought = Stream.concat(brought.stream(), FreightHolds.of(level.getServer()).take(GlobalPos.of(level.dimension(), this.worldPosition), this.destination, this.rocket.freight).stream()).toList();
                for (int i = 0; i < brought.size(); i++) {
                    this.cargo.set(i, brought.get(i));
                }
                enter(Phase.ON_THE_PAD);
            }
        }
    }

    private void enter(Phase next) {
        this.phase = next;
        this.since = this.level.getGameTime();
        changed();
    }

    /** It began when the last one was over, even if nobody was near then. So it catches up. */
    private void follow(Phase next) {
        long over = this.since + ticks();
        this.phase = next;
        this.since = over;
        changed();
    }

    private int ticks() {
        return this.phase == Phase.AWAY ? this.destination.flight : this.phase.ticks;
    }

    /** As if so much time had passed. */
    void skip(int ticks) {
        this.since -= ticks;
    }

    private boolean isWhole(ServerLevel level) {
        return this.sizes.pattern().status(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    private boolean seesSky(Level level) {
        return level.canSeeSky(pad().above(this.rocket.padHeight));
    }

    private Direction facing() {
        return getBlockState().getValue(MissionControlBlock.FACING);
    }

    private BlockPos pad() {
        return MissionControlBlock.pad(this.worldPosition, facing(), this.rocket);
    }

    /** Fire and smoke below the rocket. Nobody should stand on the pad. */
    private void burn(ServerLevel level) {
        double height = height(0);
        Vec3 nozzle = Vec3.atBottomCenterOf(pad().above()).add(0, height, 0);
        if (level.getGameTime() % 2 == 0) {
            particles(level, ParticleTypes.FLAME, nozzle, 12, 0.3 * this.rocket.scale);
            particles(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, nozzle, 4, 0.4 * this.rocket.scale);
            if (height < this.rocket.padHeight) {
                particles(level, ParticleTypes.LARGE_SMOKE, Vec3.atBottomCenterOf(pad().above()), 20, 1.8 * this.rocket.scale);
            }
        }
        if (level.getGameTime() % 5 == 0) {
            sound(level, height, SoundEvents.BLAZE_SHOOT, LOUD, 0.5F);
        }
        if (height < this.rocket.padHeight && level.getGameTime() % 10 == 0) {
            int radius = this.rocket.padBack - 1;
            for (LivingEntity burnt : level.getEntitiesOfClass(LivingEntity.class, new AABB(pad().above()).inflate(radius, 0, radius).expandTowards(0, 2, 0), near -> !(near.getVehicle() instanceof RocketSeat))) {
                burnt.igniteForSeconds(4);
                burnt.hurt(level.damageSources().inFire(), HOT);
            }
        }
    }

    private static void particles(ServerLevel level, ParticleOptions kind, Vec3 at, int count, double spread) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(at) < FAR * FAR) {
                level.sendParticles(player, kind, true, at.x, at.y, at.z, count, spread, 0.1, spread, 0.02);
            }
        }
    }

    private void sound(ServerLevel level, double height, SoundEvent sound, float loud, float pitch) {
        level.playSound(null, pad().getX() + 0.5, pad().getY() + height, pad().getZ() + 0.5, sound, SoundSource.BLOCKS, loud, pitch);
    }

    private void tell(ServerLevel level, Component text) {
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(this.worldPosition, NEAR)) {
                player.displayClientMessage(text, true);
            }
        }
    }

    private boolean hasCargo() {
        return this.cargo.stream().anyMatch(stack -> !stack.isEmpty());
    }

    /** Whether there was anything. */
    boolean unload(Player player) {
        if (!hasCargo()) {
            return false;
        }
        for (int i = 0; i < this.cargo.size(); i++) {
            player.getInventory().placeItemBackInInventory(this.cargo.set(i, ItemStack.EMPTY));
        }
        setChanged();
        return true;
    }

    /** Whoever breaks it gets the parts of the rocket back, wherever it is. */
    void dropContents() {
        for (int i = 0; i < this.rocket.needs.size(); i++) {
            Item item = this.rocket.needs.get(i).item().get();
            for (int left = this.delivered[i]; left > 0; left -= item.getDefaultMaxStackSize()) {
                Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), new ItemStack(item, Math.min(left, item.getDefaultMaxStackSize())));
            }
        }
        Containers.dropContents(this.level, this.worldPosition, this.cargo);
    }

    /** What the rocket still lacks, or null. */
    @Nullable
    private Component problem() {
        if (Planet.of(this.level) != null) {
            return Component.translatable("message.rttc.moon.here");
        }
        if (hasCargo()) {
            return Component.translatable("message.rttc.moon.cargo");
        }
        boolean parts = built() < 1;
        List<Component> missing = new ArrayList<>();
        for (int i = parts ? 0 : this.rocket.parts; i < (parts ? this.rocket.parts : this.rocket.needs.size()); i++) {
            if (missing(i) > 0) {
                missing.add(Component.translatable("message.rttc.multiblock.count", missing(i), this.rocket.needs.get(i).item().get().getDescription()));
            }
        }
        if (!parts && this.tank.getSpace() > 0) {
            missing.add(Component.translatable("message.rttc.moon.fuel", Mth.positiveCeilDiv(this.tank.getSpace(), FluidType.BUCKET_VOLUME)));
        }
        if (!parts && this.rocket.oxygen > 0 && this.oxygen.getSpace() > 0) {
            missing.add(Component.translatable("message.rttc.moon.oxygen", Mth.positiveCeilDiv(this.oxygen.getSpace(), FluidType.BUCKET_VOLUME)));
        }
        if (!parts && this.energy.energy() < this.rocket.energy) {
            missing.add(Component.translatable("message.rttc.moon.power", (int) (100 * this.energy.energy() / this.rocket.energy)));
        }
        return missing.isEmpty() ? null : Component.translatable(parts ? "message.rttc.moon.parts" : "message.rttc.moon.supplies", ComponentUtils.formatList(missing, part -> part));
    }

    @Override
    public Component describe() {
        long seconds = Math.max(0, this.since + ticks() - this.level.getGameTime()) / 20;
        return switch (this.phase) {
            case ON_THE_PAD -> {
                Component problem = problem();
                yield problem != null ? problem : Component.translatable(seesSky(this.level) ? "message.rttc.moon.ready" : "message.rttc.moon.no_sky");
            }
            case COUNTDOWN -> this.rocket.seats == 1 ? Component.translatable("message.rttc.moon.countdown", seconds)
                    : Component.translatable("message.rttc.moon.countdown.seats", seconds, this.rocket.seats);
            case RISING -> Component.translatable("message.rttc.moon.rising");
            case AWAY -> Component.translatable("message.rttc.moon.away", this.destination.title(), seconds / 60, String.format("%02d", seconds % 60));
            case LANDING -> Component.translatable("message.rttc.moon.back");
        };
    }

    /** On the pad: how much of what it needs is there. After that: how far it has come. */
    @Override
    public Reading reading() {
        if (this.phase == Phase.ON_THE_PAD) {
            double sum = this.tank.getFluidAmount() / (double) this.rocket.fuel + this.energy.energy() / this.rocket.energy;
            int total = this.rocket.needs.size() + 2;
            if (this.rocket.oxygen > 0) {
                sum += this.oxygen.getFluidAmount() / (double) this.rocket.oxygen;
                total++;
            }
            for (int i = 0; i < this.rocket.needs.size(); i++) {
                sum += this.delivered[i] / (double) this.rocket.needs.get(i).count();
            }
            return new Reading(sum / total, describe());
        }
        return new Reading(Math.clamp((this.level.getGameTime() - this.since) / (double) ticks(), 0, 1), describe());
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        if (this.phase == Phase.ON_THE_PAD && !MissionControlBlock.isHatch(this.worldPosition, facing(), this.rocket, hatch)
                && MissionControlBlock.isAnyHatch(this.worldPosition, facing(), hatch)) {
            look();
        }
        return MissionControlBlock.isHatch(this.worldPosition, facing(), this.rocket, hatch) ? this.inlet : null;
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLook(tag);
        tag.put("fuel", this.tank.writeToNBT(registries, new CompoundTag()));
        if (!this.oxygen.isEmpty()) {
            tag.put("oxygen", this.oxygen.writeToNBT(registries, new CompoundTag()));
        }
        ContainerHelper.saveAllItems(tag, this.cargo, registries);
        tag.putInt("flights", this.flights);
        this.capsules.forEach((planet, pos) -> tag.put("capsule_" + planet.name(), NbtUtils.writeBlockPos(pos)));
    }

    private void saveLook(CompoundTag tag) {
        tag.putInt("size", this.sizes.current());
        tag.putInt("destination", this.destination.ordinal());
        tag.putIntArray("delivered", this.delivered);
        tag.putInt("phase", this.phase.ordinal());
        tag.putLong("since", this.since);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        this.sizes.setCurrent(tag.getInt("size"));
        this.rocket = Rocket.bySize(this.sizes.current());
        this.destination = Planet.values()[Mth.clamp(tag.getInt("destination"), 0, Planet.values().length - 1)];
        this.delivered = new int[this.rocket.needs.size()];
        resize(); // before energy and fluids are read, or they would be cut to the small size
        super.loadAdditional(tag, registries);
        int[] saved = tag.getIntArray("delivered");
        for (int i = 0; i < Math.min(saved.length, this.rocket.needs.size()); i++) {
            this.delivered[i] = Mth.clamp(saved[i], 0, this.rocket.needs.get(i).count());
        }
        this.phase = Phase.values()[Mth.clamp(tag.getInt("phase"), 0, Phase.values().length - 1)];
        this.since = tag.getLong("since");
        this.tank.readFromNBT(registries, tag.getCompound("fuel"));
        this.oxygen.readFromNBT(registries, tag.getCompound("oxygen"));
        this.cargo.clear();
        ContainerHelper.loadAllItems(tag, this.cargo, registries);
        this.flights = tag.getInt("flights");
        this.capsules.clear();
        for (Planet planet : Planet.values()) {
            NbtUtils.readBlockPos(tag, "capsule_" + planet.name()).ifPresent(pos -> this.capsules.put(planet, pos));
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

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.tank);
        if (this.rocket.oxygen > 0) {
            panel.tank(this.oxygen);
        }
        panel.gauge(Panel.Look.SHAFT, this::built, () -> Component.translatable("gui.rttc.panel.built", Math.round(100 * built())));
        if (this.rocket.reaches(Planet.MARS)) {
            panel.button(() -> Component.translatable("gui.rttc.panel.destination", this.destination.title()), player -> choose());
        }
        panel.button("gui.rttc.panel.unload", this::unload).button("gui.rttc.panel.launch", player -> launch(player.serverLevel())).button("gui.rttc.panel.board", player -> {
            if (board(player.serverLevel(), player)) {
                player.closeContainer();
            }
        });
    }
}
