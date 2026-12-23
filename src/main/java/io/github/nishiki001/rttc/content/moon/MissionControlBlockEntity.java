package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.machine.Panel;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.NbtUtils;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Builds the rocket, loads it, counts down and waits until it comes home. The flight is only a phase and the time it began: there is no
 * entity that could get lost, and it goes on while nobody is near.
 */
public class MissionControlBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, Described, Reading.Source {
    /** In ticks; 0 lasts until something happens. */
    public enum Phase {
        ON_THE_PAD(0), COUNTDOWN(200), RISING(200), AWAY(6000), LANDING(200);

        final int ticks;

        Phase(int ticks) {
            this.ticks = ticks;
        }
    }

    /** Parts are needed once, the rest for each flight. */
    private record Need(Supplier<? extends Item> item, int count) {}

    private static final List<Need> NEEDS = List.of(new Need(ModItems.STEEL_PLATE, 64), new Need(ModItems.CIRCUIT, 16), new Need(ModItems.BATTERY, 4), new Need(ModItems.URANIUM_INGOT, 4), new Need(ModItems.CANNED_FOOD, 8),
            new Need(ModItems.COFFEE, 4));
    private static final int PARTS = 4;
    /** In mB. */
    public static final int FUEL = 16 * FluidType.BUCKET_VOLUME;
    /** In joules. */
    public static final int ENERGY = 1_000_000;
    private static final int WATTS = 20_000, INTERVAL = 20, CARGO = 3;
    private static final int ROCKS = 24, MORE_ROCKS = 17, CHEESE = 4, MORE_CHEESE = 5;
    /** Blocks a tick, each tick. */
    private static final double FASTER = 0.012;
    /** How far away one hears it, sees its smoke and is told about it. */
    private static final int NEAR = 24, FAR = 256, LOUD = 8;
    private static final float HOT = 8;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);
    public final FluidTank tank = new SavedTank(this, FUEL, fluid -> fluid.is(ModFluids.ROCKET_FUEL.source));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    private final int[] delivered = new int[NEEDS.size()];
    private final NonNullList<ItemStack> cargo = NonNullList.withSize(CARGO, ItemStack.EMPTY);
    private Phase phase = Phase.ON_THE_PAD;
    private long since;
    private int flights;
    /** Where it brings travellers on the moon. */
    @Nullable
    private BlockPos capsule;

    /** A slot for each thing it needs, which only goes in, and then what the rocket brought, which only comes out. */
    public final IItemHandler items = new IItemHandler() {
        @Override
        public int getSlots() {
            return NEEDS.size() + CARGO;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot >= NEEDS.size() ? cargo.get(slot - NEEDS.size()) : delivered[slot] == 0 ? ItemStack.EMPTY : new ItemStack(NEEDS.get(slot).item.get(), delivered[slot]);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            int taken = isItemValid(slot, stack) ? Math.min(stack.getCount(), missing(slot)) : 0;
            if (taken > 0 && !simulate) {
                delivered[slot] += taken;
                if (slot < PARTS) {
                    changed(); // one can see it grow
                } else {
                    setChanged();
                }
            }
            return taken <= 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < NEEDS.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = cargo.get(slot - NEEDS.size());
            if (simulate) {
                return stack.copyWithCount(Math.min(amount, stack.getCount()));
            }
            setChanged();
            return stack.split(amount);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < NEEDS.size() ? NEEDS.get(slot).count : Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < NEEDS.size() && stack.is(NEEDS.get(slot).item.get());
        }
    };

    public MissionControlBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MISSION_CONTROL.get(), pos, state, new EnergyStore(ENERGY, WATTS / 20.0));
    }

    public Phase phase() {
        return this.phase;
    }

    private int missing(int slot) {
        return NEEDS.get(slot).count - this.delivered[slot];
    }

    /** How much of the rocket stands there, from 0 to 1. */
    public float built() {
        int have = 0, all = 0;
        for (int i = 0; i < PARTS; i++) {
            have += this.delivered[i];
            all += NEEDS.get(i).count;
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
            if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0 && level.hasNeighborSignal(this.worldPosition)) {
                launch(level);
            }
            return;
        }
        long left = this.since + this.phase.ticks - level.getGameTime();
        if (left <= 0) {
            next(level);
        } else if (this.phase == Phase.COUNTDOWN && left % 20 == 0) {
            tell(level, Component.literal(Long.toString(left / 20)).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            sound(level, 0, SoundEvents.NOTE_BLOCK_BIT.value(), 2, left == 20 ? 1.6F : 0.8F);
        } else if (this.phase != Phase.COUNTDOWN && this.phase != Phase.AWAY) {
            burn(level);
        }
    }

    /** The button. Does nothing if something is missing; {@link #describe} says what. */
    void launch(ServerLevel level) {
        if (problem() == null && isWhole(level) && seesSky(level)) {
            enter(Phase.COUNTDOWN);
        }
    }

    /** During the countdown there is a seat for one. */
    boolean board(ServerLevel level, Player player) {
        BlockPos pad = pad();
        if (this.phase != Phase.COUNTDOWN || player.isPassenger() || !level.getEntitiesOfClass(RocketSeat.class, new AABB(pad.above()).expandTowards(0, 3, 0)).isEmpty()) {
            return false;
        }
        RocketSeat seat = new RocketSeat(level, this.worldPosition, pad);
        level.addFreshEntity(seat);
        return player.startRiding(seat, true);
    }

    @Nullable
    BlockPos capsule() {
        return this.capsule;
    }

    void setCapsule(BlockPos capsule) {
        this.capsule = capsule;
        setChanged();
    }

    private void next(ServerLevel level) {
        switch (this.phase) {
            case COUNTDOWN -> {
                MultiblockPattern.Status pad = MissionControlBlock.PATTERN.status(level, this.worldPosition, facing());
                if (pad == MultiblockPattern.Status.UNLOADED) {
                    return; // nobody knows
                }
                boolean damaged = problem() != null || pad != MultiblockPattern.Status.FORMED;
                if (damaged || !seesSky(level)) {
                    enter(Phase.ON_THE_PAD);
                    tell(level, Component.translatable(damaged ? "message.rttc.moon.aborted" : "message.rttc.moon.roof"));
                    return;
                }
                for (int i = PARTS; i < NEEDS.size(); i++) {
                    this.delivered[i] = 0;
                }
                this.tank.drain(FUEL, IFluidHandler.FluidAction.EXECUTE);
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
                this.cargo.set(0, new ItemStack(ModItems.MOON_ROCK.get(), ROCKS + level.random.nextInt(MORE_ROCKS)));
                this.cargo.set(1, new ItemStack(ModItems.MOON_CHEESE.get(), CHEESE + level.random.nextInt(MORE_CHEESE)));
                if (this.flights++ == 0) {
                    this.cargo.set(2, ModItems.RECORDS.getLast().toStack());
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
        long over = this.since + this.phase.ticks;
        this.phase = next;
        this.since = over;
        changed();
    }

    /** As if so much time had passed. */
    void skip(int ticks) {
        this.since -= ticks;
    }

    private boolean isWhole(ServerLevel level) {
        return MissionControlBlock.PATTERN.status(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    private boolean seesSky(Level level) {
        return level.canSeeSky(pad().above(MissionControlBlock.HEIGHT));
    }

    private Direction facing() {
        return getBlockState().getValue(MissionControlBlock.FACING);
    }

    private BlockPos pad() {
        return MissionControlBlock.pad(this.worldPosition, facing());
    }

    /** Fire and smoke below the rocket. Nobody should stand on the pad. */
    private void burn(ServerLevel level) {
        double height = height(0);
        Vec3 nozzle = Vec3.atBottomCenterOf(pad().above()).add(0, height, 0);
        if (level.getGameTime() % 2 == 0) {
            particles(level, ParticleTypes.FLAME, nozzle, 12, 0.3);
            particles(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, nozzle, 4, 0.4);
            if (height < MissionControlBlock.HEIGHT) {
                particles(level, ParticleTypes.LARGE_SMOKE, Vec3.atBottomCenterOf(pad().above()), 20, 1.8);
            }
        }
        if (level.getGameTime() % 5 == 0) {
            sound(level, height, SoundEvents.BLAZE_SHOOT, LOUD, 0.5F);
        }
        if (height < MissionControlBlock.HEIGHT && level.getGameTime() % 10 == 0) {
            for (LivingEntity burnt : level.getEntitiesOfClass(LivingEntity.class, new AABB(pad().above()).inflate(1, 0, 1).expandTowards(0, 2, 0), near -> !(near.getVehicle() instanceof RocketSeat))) {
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
        for (int i = 0; i < CARGO; i++) {
            player.getInventory().placeItemBackInInventory(this.cargo.set(i, ItemStack.EMPTY));
        }
        setChanged();
        return true;
    }

    /** Whoever breaks it gets the parts of the rocket back, wherever it is. */
    void dropContents() {
        for (int i = 0; i < NEEDS.size(); i++) {
            Item item = NEEDS.get(i).item.get();
            for (int left = this.delivered[i]; left > 0; left -= item.getDefaultMaxStackSize()) {
                Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), new ItemStack(item, Math.min(left, item.getDefaultMaxStackSize())));
            }
        }
        Containers.dropContents(this.level, this.worldPosition, this.cargo);
    }

    /** What the rocket still lacks, or null. */
    @Nullable
    private Component problem() {
        if (Moon.isMoon(this.level)) {
            return Component.translatable("message.rttc.moon.here");
        }
        if (hasCargo()) {
            return Component.translatable("message.rttc.moon.cargo");
        }
        boolean parts = built() < 1;
        List<Component> missing = new ArrayList<>();
        for (int i = parts ? 0 : PARTS; i < (parts ? PARTS : NEEDS.size()); i++) {
            if (missing(i) > 0) {
                missing.add(Component.translatable("message.rttc.multiblock.count", missing(i), NEEDS.get(i).item.get().getDescription()));
            }
        }
        if (!parts && this.tank.getSpace() > 0) {
            missing.add(Component.translatable("message.rttc.moon.fuel", Mth.positiveCeilDiv(this.tank.getSpace(), FluidType.BUCKET_VOLUME)));
        }
        if (!parts && this.energy.energy() < ENERGY) {
            missing.add(Component.translatable("message.rttc.moon.power", (int) (100 * this.energy.energy() / ENERGY)));
        }
        return missing.isEmpty() ? null : Component.translatable(parts ? "message.rttc.moon.parts" : "message.rttc.moon.supplies", ComponentUtils.formatList(missing, part -> part));
    }

    @Override
    public Component describe() {
        long seconds = Math.max(0, this.since + this.phase.ticks - this.level.getGameTime()) / 20;
        return switch (this.phase) {
            case ON_THE_PAD -> {
                Component problem = problem();
                yield problem != null ? problem : Component.translatable(seesSky(this.level) ? "message.rttc.moon.ready" : "message.rttc.moon.no_sky");
            }
            case COUNTDOWN -> Component.translatable("message.rttc.moon.countdown", seconds);
            case RISING -> Component.translatable("message.rttc.moon.rising");
            case AWAY -> Component.translatable("message.rttc.moon.away", seconds / 60, String.format("%02d", seconds % 60));
            case LANDING -> Component.translatable("message.rttc.moon.back");
        };
    }

    /** On the pad: how much of what it needs is there. After that: how far it has come. */
    @Override
    public Reading reading() {
        if (this.phase == Phase.ON_THE_PAD) {
            double sum = this.tank.getFluidAmount() / (double) FUEL + this.energy.energy() / ENERGY;
            for (int i = 0; i < NEEDS.size(); i++) {
                sum += this.delivered[i] / (double) NEEDS.get(i).count;
            }
            return new Reading(sum / (NEEDS.size() + 2), describe());
        }
        return new Reading(Math.clamp((this.level.getGameTime() - this.since) / (double) this.phase.ticks, 0, 1), describe());
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(MissionControlBlock.fuelHatch(this.worldPosition, facing())) ? this.inlet : null;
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
        ContainerHelper.saveAllItems(tag, this.cargo, registries);
        tag.putInt("flights", this.flights);
        if (this.capsule != null) {
            tag.put("capsule", NbtUtils.writeBlockPos(this.capsule));
        }
    }

    private void saveLook(CompoundTag tag) {
        tag.putIntArray("delivered", this.delivered);
        tag.putInt("phase", this.phase.ordinal());
        tag.putLong("since", this.since);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] saved = tag.getIntArray("delivered");
        for (int i = 0; i < Math.min(saved.length, NEEDS.size()); i++) {
            this.delivered[i] = Mth.clamp(saved[i], 0, NEEDS.get(i).count);
        }
        this.phase = Phase.values()[Mth.clamp(tag.getInt("phase"), 0, Phase.values().length - 1)];
        this.since = tag.getLong("since");
        this.tank.readFromNBT(registries, tag.getCompound("fuel"));
        this.cargo.clear();
        ContainerHelper.loadAllItems(tag, this.cargo, registries);
        this.flights = tag.getInt("flights");
        this.capsule = NbtUtils.readBlockPos(tag, "capsule").orElse(null);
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
        panel.tank(this.tank).gauge(Panel.Look.SHAFT, this::built, () -> Component.translatable("gui.rttc.panel.built", Math.round(100 * built())));
        panel.button("gui.rttc.panel.unload", this::unload).button("gui.rttc.panel.launch", player -> launch(player.serverLevel())).button("gui.rttc.panel.board", player -> {
            if (board(player.serverLevel(), player)) {
                player.closeContainer();
            }
        });
    }
}
