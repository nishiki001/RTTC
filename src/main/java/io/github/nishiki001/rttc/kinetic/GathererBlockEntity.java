package io.github.nishiki001.rttc.kinetic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/** A machine that breaks blocks in the world and puts what they drop out at its {@link #outlet}. It waits, and needs no power, while that is full. */
public abstract class GathererBlockEntity extends BlockEntity implements KineticMachine {
    private final int power;
    private final Ejector ejector = new Ejector(this);
    private final List<ItemStack> gathered = new ArrayList<>();
    private int ejectIn;
    private long lastTick;

    protected GathererBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int power) {
        super(type, pos, state);
        this.power = power;
    }

    /** Whether it has a reason to turn at all, apart from what it holds. */
    protected boolean isReady() {
        return true;
    }

    /** The side where things come out. */
    public Direction outlet() {
        return getBlockState().getValue(FacingMachineBlock.FACING);
    }

    /** Only while there is room for more. */
    protected abstract void work(ServerLevel level);

    @Override
    public int demand() {
        return isReady() && this.gathered.isEmpty() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.power : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component problem() {
        return this.gathered.isEmpty() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    public final void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if (this.gathered.isEmpty()) {
            work(level);
        } else if (--this.ejectIn <= 0) {
            eject(level);
        }
    }

    /** Whether everybody lets a machine break this. */
    private static boolean isAllowed(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        return level.mayInteract(player, pos) && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
    }

    /** Breaks it with this tool. Returns what it dropped, for {@link #put}, or null if that wasn't allowed. */
    @Nullable
    protected final List<ItemStack> take(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        if (!isAllowed(level, pos, state)) {
            return null;
        }
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, pos, null, null, tool));
        level.destroyBlock(pos, false);
        return drops;
    }

    /** Out at the outlet; it keeps what has no room there. */
    protected final void put(ServerLevel level, List<ItemStack> stacks) {
        stacks.stream().filter(s -> !s.isEmpty()).forEach(this.gathered::add);
        eject(level);
    }

    private void eject(ServerLevel level) {
        this.ejectIn = Ejector.INTERVAL;
        boolean changed = false;
        for (int i = this.gathered.size() - 1; i >= 0; i--) {
            ItemStack stack = this.gathered.get(i), rest = this.ejector.eject(level, outlet(), stack);
            changed |= rest.getCount() != stack.getCount();
            if (rest.isEmpty()) {
                this.gathered.remove(i);
            } else {
                this.gathered.set(i, rest);
            }
        }
        if (changed) {
            setChanged();
        }
    }

    /** When the machine is broken. */
    public void dropContents() {
        this.gathered.forEach(s -> Block.popResource(this.level, this.worldPosition, s));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag items = new ListTag();
        this.gathered.forEach(s -> items.add(s.save(registries)));
        tag.put("dug", items);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.gathered.clear();
        tag.getList("dug", Tag.TAG_COMPOUND).forEach(t -> ItemStack.parse(registries, t).ifPresent(this.gathered::add));
    }
}
