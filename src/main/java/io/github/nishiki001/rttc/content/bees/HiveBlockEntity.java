package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Swarms, frames and combs, and how far it is with the next comb and the next young swarm. */
public class HiveBlockEntity extends BlockEntity implements Described, MenuProvider {
    /** How many kinds of flowers make bees faster. */
    public static final int MOST_FLOWERS = 5;
    /** Steps with a pair and room for the young swarm until that is there: five minutes. */
    static final int BROOD = 30;
    private static final int EVENING = 13000, PERCENT = 100, RIGHT_AIR = 150;
    private static final StringRepresentable.EnumCodec<BeeBreed> BREEDS = StringRepresentable.fromEnum(BeeBreed::values);
    private static final Surroundings NOTHING = new Surroundings(0, BeeClimate.MILD, Set.of(), null);

    public final HiveTier tier;
    final HiveInventory items;
    public final HiveInventory.Outside outside;
    /** For each swarm, in percent of a flower's visit. */
    private final int[] progress;
    private final HiveReport.State[] states;
    /** Who lived there last, to tell a new swarm from the same one put back. */
    private final BeeBreed[] settled;
    /** Whether anybody looked around since it was loaded. */
    private boolean looked;
    private int brood;
    /** What the brood is going to be. */
    @Nullable
    private BeeBreed young;
    private boolean hasHome;
    /** Then its own changes don't need another look around. */
    private boolean working;
    private Surroundings around = NOTHING;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case HiveReport.FLOWERS -> Math.min(HiveBlockEntity.this.around.flowers, MOST_FLOWERS);
                case HiveReport.CLIMATE -> HiveBlockEntity.this.around.climate.ordinal();
                case HiveReport.YOUNG -> HiveReport.number(HiveBlockEntity.this.young);
                case HiveReport.BROOD -> HiveBlockEntity.this.hasHome ? HiveBlockEntity.this.brood * PERCENT / BROOD : -1;
                case HiveReport.SETTING, HiveReport.STORED, HiveReport.TEMPERATURE, HiveReport.HUMIDITY -> climateControl(index);
                default -> {
                    int swarm = (index - HiveReport.STATE) % HiveReport.MOST_SWARMS;
                    if (swarm >= HiveBlockEntity.this.tier.swarms) {
                        yield 0;
                    }
                    yield index >= HiveReport.BREED ? HiveReport.number(breed(swarm))
                            : index >= HiveReport.PROGRESS ? HiveBlockEntity.this.progress[swarm] / HiveBlockEntity.this.tier.effort : HiveBlockEntity.this.states[swarm].ordinal();
                }
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return HiveReport.SIZE;
        }
    };

    public HiveBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.HIVE.get(), pos, state);
    }

    protected HiveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.tier = ((HiveBlock) state.getBlock()).tier;
        this.progress = new int[this.tier.swarms];
        this.states = new HiveReport.State[this.tier.swarms];
        Arrays.fill(this.states, HiveReport.State.NONE);
        this.settled = new BeeBreed[this.tier.swarms];
        this.items = new HiveInventory(this.tier) {
            @Override
            protected void onContentsChanged(int slot) {
                changed(slot);
            }
        };
        this.outside = new HiveInventory.Outside(this.items);
    }

    /** What there is in reach: kinds of flowers, breeds in other hives, and one of those that has no bees at all. */
    private record Surroundings(int flowers, BeeClimate climate, Set<BeeBreed> neighbours, @Nullable HiveBlockEntity empty) {}

    @Nullable
    public BeeBreed breed(int swarm) {
        return BeeBreed.of(this.items.getStackInSlot(swarm));
    }

    boolean hasBees() {
        for (int i = 0; i < this.tier.swarms; i++) {
            if (breed(i) != null) {
                return true;
            }
        }
        return false;
    }

    private void changed(int slot) {
        setChanged();
        if (!(this.level instanceof ServerLevel server)) {
            return;
        }
        if (slot < this.tier.swarms && breed(slot) != this.settled[slot]) {
            this.settled[slot] = breed(slot);
            this.progress[slot] = 0;
            if (breed(slot) != null) {
                schedule(server);
                server.playSound(null, this.worldPosition, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1, 1);
            }
        }
        if (slot < this.tier.inputs() && !this.working) {
            refresh(server, isDay(server), server.isRaining());
        }
    }

    /** Comparators may be at the upper half, too. */
    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && this.tier == HiveTier.BEE_TOWER) {
            this.level.updateNeighbourForOutputSignal(this.worldPosition.above(), getBlockState().getBlock());
        }
    }

    private void schedule(ServerLevel level) {
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), HiveBlock.STEP);
    }

    /** A copy from a structure or a command has no tick yet. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (hasBees() && this.level instanceof ServerLevel server && !server.getBlockTicks().hasScheduledTick(this.worldPosition, getBlockState().getBlock())) {
            schedule(server);
        }
    }

    /** Whether all of it is there. */
    protected boolean isWhole(ServerLevel level) {
        return true;
    }

    protected BeeClimate climate(ServerLevel level) {
        return BeeClimate.at(level, this.worldPosition);
    }

    /** Then they work day and night, in any weather. */
    protected boolean isLit() {
        return false;
    }

    /** Whether somebody has made the air just as they like it. */
    protected boolean isAirRight(BeeBreed breed) {
        return false;
    }

    /** For the screen: {@link HiveReport#SETTING} to {@link HiveReport#HUMIDITY}. */
    protected int climateControl(int index) {
        return 0;
    }

    void work(ServerLevel level, boolean day, boolean rain) {
        refresh(level, day, rain);
        this.working = true;
        boolean any = false;
        for (int i = 0; i < this.tier.swarms; i++) {
            if (this.states[i].works()) {
                any = true;
                gather(level, i, breed(i));
            }
        }
        if (any && this.young != null && this.hasHome && ++this.brood >= BROOD) {
            this.brood = 0;
            ItemStack swarm = ModItems.SWARMS.get(this.young).toStack();
            if (this.tier.swarms > 1) {
                this.items.store(swarm);
            } else {
                this.around.empty.items.setStackInSlot(0, swarm);
            }
        }
        this.working = false;
        setChanged();
    }

    private void gather(ServerLevel level, int swarm, BeeBreed breed) {
        int bonus = PERCENT, whole = this.tier.effort * PERCENT;
        for (int slot = this.tier.swarms; slot < this.tier.inputs(); slot++) {
            bonus += this.items.getStackInSlot(slot).getItem() instanceof FrameItem frame ? frame.bonus : 0;
        }
        this.progress[swarm] += breed.speed(this.around.flowers) * bonus * breed.speedIn(this.around.climate, isInsulated()) / PERCENT * (isAirRight(breed) ? RIGHT_AIR : PERCENT) / PERCENT;
        while (this.progress[swarm] >= whole && hasRoom() && this.items.store(breed.combs())) {
            this.progress[swarm] -= whole;
            wearFrames(level);
        }
        this.progress[swarm] = Math.min(this.progress[swarm], whole);
    }

    /** All of them, but those of a grand apiary take turns. */
    private void wearFrames(ServerLevel level) {
        int freshest = -1;
        for (int slot = this.tier.swarms; slot < this.tier.inputs(); slot++) {
            ItemStack frame = this.items.getStackInSlot(slot);
            if (frame.isEmpty()) {
                continue;
            }
            if (this.tier != HiveTier.GRAND_APIARY) {
                wear(level, slot);
            } else if (freshest < 0 || left(frame) > left(this.items.getStackInSlot(freshest))) {
                freshest = slot;
            }
        }
        if (freshest >= 0) {
            wear(level, freshest);
        }
    }

    private static int left(ItemStack frame) {
        return frame.getMaxDamage() - frame.getDamageValue();
    }

    private void wear(ServerLevel level, int slot) {
        ItemStack frame = this.items.getStackInSlot(slot).copy();
        frame.hurtAndBreak(1, level, null, item -> {});
        this.items.setStackInSlot(slot, frame);
    }

    private boolean isInsulated() {
        for (int slot = this.tier.swarms; slot < this.tier.inputs(); slot++) {
            if (this.items.getStackInSlot(slot).getItem() instanceof FrameItem frame && frame.insulates) {
                return true;
            }
        }
        return false;
    }

    /** Looks around and finds out what everybody does; without doing any work. */
    protected final void refresh(ServerLevel level, boolean day, boolean rain) {
        this.looked = true;
        boolean awake = false, busy = false, room = hasRoom(), whole = isWhole(level), lit = isLit();
        for (int i = 0; i < this.tier.swarms; i++) {
            awake |= whole && breed(i) != null && (lit || breed(i).isAwake(day, rain));
        }
        this.around = awake ? look(level) : NOTHING;
        for (int i = 0; i < this.tier.swarms; i++) {
            BeeBreed breed = breed(i);
            int speed = breed == null ? 0 : breed.speedIn(this.around.climate, isInsulated());
            this.states[i] = breed == null ? HiveReport.State.NONE : !whole ? HiveReport.State.BROKEN : breed.isPicky() && this.tier != HiveTier.GRAND_APIARY ? HiveReport.State.PICKY
                    : !lit && !breed.isAwake(day, rain) ? HiveReport.State.ASLEEP : speed == 0 ? HiveReport.State.BAD_CLIMATE
                    : this.around.flowers == 0 ? HiveReport.State.NO_FLOWERS : !room ? HiveReport.State.FULL : speed < PERCENT ? HiveReport.State.SLOW : HiveReport.State.WORKING;
            busy |= this.states[i].works();
        }
        if (getBlockState().getValue(HiveBlock.BUSY) != busy) {
            level.setBlock(this.worldPosition, getBlockState().setValue(HiveBlock.BUSY, busy), Block.UPDATE_CLIENTS);
        }
        if (awake || !hasBees()) { // those that sleep go on tomorrow
            BeeBreed next = nextYoung();
            if (next != this.young) { // another pair, so from the start
                this.young = next;
                this.brood = 0;
            }
        }
        this.hasHome = whole && this.young != null && (this.tier.swarms > 1 ? !isWaiting(this.young) && hasRoom() : this.around.empty != null);
    }

    /** From two that live here, or else from one of them and a neighbour; rather a new breed than one of the same, and rather one that isn't waiting already. */
    @Nullable
    private BeeBreed nextYoung() {
        Set<BeeBreed> fresh = EnumSet.noneOf(BeeBreed.class);
        BeeBreed same = null;
        for (int i = 0; i < this.tier.swarms; i++) {
            for (int j = i + 1; j < this.tier.swarms; j++) {
                same = cross(breed(i), breed(j), fresh, same);
            }
        }
        if (fresh.isEmpty() && same == null) {
            for (int i = 0; i < this.tier.swarms; i++) {
                for (BeeBreed neighbour : this.around.neighbours) {
                    same = cross(breed(i), neighbour, fresh, same);
                }
            }
        }
        if (fresh.isEmpty()) {
            return same;
        }
        if (fresh.contains(this.young) && !isWaiting(this.young)) {
            return this.young; // it goes on with what it has begun
        }
        return fresh.stream().filter(breed -> !isWaiting(breed)).findFirst().orElse(fresh.iterator().next());
    }

    /** Adds what comes out of them if that is a new breed, and returns the first of those that are the same as their parents. */
    @Nullable
    private BeeBreed cross(@Nullable BeeBreed one, @Nullable BeeBreed other, Set<BeeBreed> fresh, @Nullable BeeBreed same) {
        BeeBreed young = one == null || other == null ? null : BeeBreed.cross(one, other);
        if (young == null || young.isPicky() && this.tier != HiveTier.GRAND_APIARY) {
            return same;
        }
        if (young == one && young == other) {
            return same == null ? young : same;
        }
        fresh.add(young);
        return same;
    }

    /** Only one young swarm of a kind waits to be taken out, or they would fill everything. */
    private boolean isWaiting(BeeBreed young) {
        for (int slot = this.tier.inputs(); slot < this.items.getSlots(); slot++) {
            if (BeeBreed.of(this.items.getStackInSlot(slot)) == young) {
                return true;
            }
        }
        return false;
    }

    private Surroundings look(ServerLevel level) {
        Set<Block> flowers = new HashSet<>();
        Set<BeeBreed> neighbours = EnumSet.noneOf(BeeBreed.class);
        HiveBlockEntity empty = null;
        int range = this.tier.range, height = this.tier.upAndDown;
        for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.offset(-range, -height, -range), this.worldPosition.offset(range, height, range))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(ModTags.BEE_FLOWERS)) {
                flowers.add(state.getBlock());
            } else if (state.getBlock() instanceof HiveBlock && !pos.equals(this.worldPosition) && level.getBlockEntity(pos) instanceof HiveBlockEntity hive) {
                if (!hive.hasBees()) {
                    empty = empty == null ? hive : empty;
                }
                for (int i = 0; i < hive.tier.swarms; i++) {
                    if (hive.breed(i) != null) {
                        neighbours.add(hive.breed(i));
                    }
                }
            }
        }
        return new Surroundings(flowers.size(), climate(level), neighbours, empty);
    }

    /** By the clock, because a thunderstorm at noon counts as night for {@link Level#isDay}. */
    protected static boolean isDay(Level level) {
        return Math.floorMod(level.getDayTime(), Level.TICKS_PER_DAY) < EVENING;
    }

    /** They stop when something lies in the last slot. */
    private boolean hasRoom() {
        return this.items.getStackInSlot(this.items.getSlots() - 1).isEmpty();
    }

    /** For comparators. */
    int fill() {
        return ItemHandlerHelper.calcRedstoneFromInventory(new RangedWrapper(this.items, this.tier.inputs(), this.items.getSlots()));
    }

    void dropContents() {
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.items.getStackInSlot(slot));
        }
    }

    /** As it was at the last step, or somebody who looks at it would make it look around all the time. */
    @Override
    public Component describe() {
        if (!this.looked && this.level instanceof ServerLevel server) {
            refresh(server, isDay(server), server.isRaining());
        }
        HiveReport report = new HiveReport(this.data, this.tier);
        Component young = report.young();
        return young == null ? report.work() : Component.empty().append(report.work()).append(". ").append(young);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (this.level instanceof ServerLevel server) {
            refresh(server, isDay(server), server.isRaining());
        }
        return new HiveMenu(id, inventory, this.tier, this.items, this.data, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putIntArray("progress", this.progress);
        tag.putInt("brood", this.brood);
        if (this.young != null) {
            tag.putString("young", this.young.id);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        CompoundTag saved = tag.getCompound("items");
        saved.putInt("Size", this.items.getSlots()); // or fewer slots would come back with it
        this.items.deserializeNBT(registries, saved);
        for (int i = 0; i < this.settled.length; i++) {
            this.settled[i] = breed(i);
        }
        int[] progress = tag.getIntArray("progress");
        for (int i = 0; i < Math.min(progress.length, this.progress.length); i++) {
            this.progress[i] = Mth.clamp(progress[i], 0, this.tier.effort * PERCENT);
        }
        this.brood = tag.getInt("brood");
        this.young = BREEDS.byName(tag.getString("young"));
    }
}
