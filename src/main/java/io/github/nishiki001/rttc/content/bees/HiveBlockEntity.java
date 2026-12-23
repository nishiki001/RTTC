package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One swarm, its combs, and how far it is with the next comb and the next young swarm. */
public class HiveBlockEntity extends BlockEntity implements Described {
    /** How far bees fly to flowers and to other hives, and how many kinds of flowers make them faster. */
    public static final int RANGE = 5, UP_AND_DOWN = 2, MOST_FLOWERS = 5;
    /** Steps with a neighbour and an empty hive in reach until a young swarm moves in there: five minutes. */
    static final int BROOD = 30;
    static final int SKEP_COMBS = 8;
    private static final int EVENING = 13000;
    private static final StringRepresentable.EnumCodec<BeeBreed> BREEDS = StringRepresentable.fromEnum(BeeBreed::values);

    /** Combs only come out. */
    public final ItemStackHandler combs;
    @Nullable
    private BeeBreed breed;
    private int progress, brood;
    /** What the brood is going to be. */
    @Nullable
    private BeeBreed young;

    public HiveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HIVE.get(), pos, state);
        this.combs = new ItemStackHandler(((HiveBlock) state.getBlock()).slots) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return false;
            }

            @Override
            public int getSlotLimit(int slot) {
                return getSlots() == 1 ? SKEP_COMBS : super.getSlotLimit(slot);
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    /** What there is in reach. partner is a swarm that makes a young one together with ours. */
    private record Surroundings(int flowers, @Nullable BeeBreed partner, @Nullable HiveBlockEntity empty) {}

    @Nullable
    public BeeBreed breed() {
        return this.breed;
    }

    /** Only into an empty one. */
    void settle(BeeBreed swarm) {
        this.breed = swarm;
        this.progress = this.brood = 0;
        this.young = null;
        setChanged();
        if (this.level != null) {
            this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), HiveBlock.STEP);
            this.level.playSound(null, this.worldPosition, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1, 1);
        }
    }

    /** A copy from a structure or a command has no tick yet. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (this.breed != null && this.level instanceof ServerLevel server && !server.getBlockTicks().hasScheduledTick(this.worldPosition, getBlockState().getBlock())) {
            server.scheduleTick(this.worldPosition, getBlockState().getBlock(), HiveBlock.STEP);
        }
    }

    void work(ServerLevel level, boolean day, boolean rain) {
        Surroundings around = this.breed.isAwake(day, rain) ? look(level) : null;
        boolean busy = around != null && around.flowers > 0 && hasRoom();
        if (getBlockState().getValue(HiveBlock.BUSY) != busy) {
            level.setBlock(this.worldPosition, getBlockState().setValue(HiveBlock.BUSY, busy), Block.UPDATE_CLIENTS);
        }
        if (around == null || around.flowers == 0) {
            return;
        }
        if (busy) {
            this.progress += this.breed.speed(around.flowers);
            int effort = ((HiveBlock) getBlockState().getBlock()).effort;
            if (this.progress >= effort) {
                this.progress -= effort;
                store(new ItemStack(Items.HONEYCOMB, this.breed.combs()));
                if (this.breed == BeeBreed.ROYAL) { // which doesn't fit into a skep
                    store(ModItems.ROYAL_JELLY.toStack());
                }
            }
        }
        BeeBreed next = around.partner == null ? null : BeeBreed.cross(this.breed, around.partner);
        if (next != this.young) { // another neighbour, so from the start
            this.young = next;
            this.brood = 0;
        }
        if (next != null && around.empty != null && ++this.brood >= BROOD) {
            this.brood = 0;
            around.empty.settle(next);
        }
        setChanged();
    }

    /** Neighbours of another breed count more than those of the same, if anything comes of it. */
    private Surroundings look(Level level) {
        Set<Block> flowers = new HashSet<>();
        BeeBreed partner = null;
        HiveBlockEntity empty = null;
        for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.offset(-RANGE, -UP_AND_DOWN, -RANGE), this.worldPosition.offset(RANGE, UP_AND_DOWN, RANGE))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(ModTags.BEE_FLOWERS)) {
                flowers.add(state.getBlock());
            } else if (state.getBlock() instanceof HiveBlock && !pos.equals(this.worldPosition) && level.getBlockEntity(pos) instanceof HiveBlockEntity hive) {
                if (hive.breed == null) {
                    empty = empty == null ? hive : empty;
                } else if ((partner == null || partner == this.breed) && BeeBreed.cross(this.breed, hive.breed) != null) {
                    partner = hive.breed;
                }
            }
        }
        return new Surroundings(flowers.size(), partner, empty);
    }

    /** By the clock, because a thunderstorm at noon counts as night for {@link Level#isDay}. */
    static boolean isDay(Level level) {
        return Math.floorMod(level.getDayTime(), Level.TICKS_PER_DAY) < EVENING;
    }

    /** A skep holds a few combs. A beehouse works until its last slot is taken. */
    private boolean hasRoom() {
        ItemStack last = this.combs.getStackInSlot(this.combs.getSlots() - 1);
        return last.isEmpty() || this.combs.getSlots() == 1 && last.getCount() < this.combs.getSlotLimit(0);
    }

    /** What doesn't fit is lost. */
    private void store(ItemStack stack) {
        for (int slot = 0; slot < this.combs.getSlots() && !stack.isEmpty(); slot++) {
            ItemStack there = this.combs.getStackInSlot(slot);
            if (there.isEmpty()) {
                this.combs.setStackInSlot(slot, stack);
                return;
            }
            if (ItemStack.isSameItemSameComponents(there, stack)) {
                int moved = Math.min(stack.getCount(), Math.min(this.combs.getSlotLimit(slot), there.getMaxStackSize()) - there.getCount());
                this.combs.setStackInSlot(slot, there.copyWithCount(there.getCount() + moved));
                stack.shrink(moved);
            }
        }
    }

    boolean giveCombs(Player player) {
        boolean any = false;
        for (int slot = 0; slot < this.combs.getSlots(); slot++) {
            ItemStack stack = this.combs.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                this.combs.setStackInSlot(slot, ItemStack.EMPTY);
                ItemHandlerHelper.giveItemToPlayer(player, stack);
                any = true;
            }
        }
        return any;
    }

    boolean giveSwarm(Player player) {
        if (this.breed == null) {
            return false;
        }
        ItemHandlerHelper.giveItemToPlayer(player, ModItems.SWARMS.get(this.breed).toStack());
        this.breed = null;
        setChanged();
        this.level.setBlock(this.worldPosition, getBlockState().setValue(HiveBlock.BUSY, false), Block.UPDATE_CLIENTS);
        return true;
    }

    void dropContents() {
        for (int slot = 0; slot < this.combs.getSlots(); slot++) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.combs.getStackInSlot(slot));
        }
        if (this.breed != null) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), ModItems.SWARMS.get(this.breed).toStack());
        }
    }

    @Override
    public Component describe() {
        if (this.breed == null) {
            return Component.translatable("message.rttc.hive.empty");
        }
        Component name = this.breed.title();
        if (!this.breed.isAwake(isDay(this.level), this.level.isRaining())) {
            return Component.translatable("message.rttc.hive.asleep", name);
        }
        Surroundings around = look(this.level);
        if (around.flowers == 0) {
            return Component.translatable("message.rttc.hive.no_flowers", name, RANGE);
        }
        MutableComponent text = hasRoom() ? Component.translatable("message.rttc.hive.working", name, Math.min(around.flowers, MOST_FLOWERS), MOST_FLOWERS,
                this.progress * 100 / ((HiveBlock) getBlockState().getBlock()).effort) : Component.translatable("message.rttc.hive.full", name);
        if (around.partner != null) {
            Component young = BeeBreed.cross(this.breed, around.partner).title();
            text.append(" ").append(around.empty == null ? Component.translatable("message.rttc.hive.no_home", young) : Component.translatable("message.rttc.hive.brood", young, this.brood * 100 / BROOD));
        }
        return text;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("combs", this.combs.serializeNBT(registries));
        if (this.breed != null) {
            tag.putString("breed", this.breed.id);
            tag.putInt("progress", this.progress);
            tag.putInt("brood", this.brood);
            if (this.young != null) {
                tag.putString("young", this.young.id);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.combs.deserializeNBT(registries, tag.getCompound("combs"));
        this.breed = BREEDS.byName(tag.getString("breed"));
        this.progress = tag.getInt("progress");
        this.brood = tag.getInt("brood");
        this.young = BREEDS.byName(tag.getString("young"));
    }
}
