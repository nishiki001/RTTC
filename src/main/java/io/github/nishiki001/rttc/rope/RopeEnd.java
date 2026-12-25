package io.github.nishiki001.rttc.rope;

import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Something that ropes are tied to. Knows the others that they lead to; each of them knows this one, too. */
public abstract class RopeEnd extends BlockEntity {
    /** Where the other end is from here, so that a structure can be moved, and one of the item that the rope is made of. */
    public record Rope(BlockPos way, ItemStack item) {}

    private final int most, longest;
    private final List<Rope> ropes = new ArrayList<>();

    /** How many ropes it holds, and how long they can be, in blocks. */
    protected RopeEnd(BlockEntityType<?> type, BlockPos pos, BlockState state, int most, int longest) {
        super(type, pos, state);
        this.most = most;
        this.longest = longest;
    }

    /** Whether this can be tied to it. */
    protected abstract boolean takes(ItemStack rope);

    /** The same curve for whoever draws the rope and whoever slides down on it. */
    public RopeLine line(BlockPos other) {
        return RopeLine.between(this.worldPosition, other);
    }

    /** What is drawn for one rope: usually just that. */
    public List<RopeLine> lines(BlockPos other) {
        return List.of(line(other));
    }

    /** Why it can't be tied to that one, as the end of a message, or null. */
    @Nullable
    protected String objection(ServerLevel level, RopeEnd other) {
        return null;
    }

    /** Called for both ends, on the server. */
    protected void ropesChanged() {}

    /** How long this one can be here, in blocks. */
    protected int longest(ItemStack rope) {
        return this.longest;
    }

    /** The posts at the other ends. */
    public List<BlockPos> others() {
        return this.ropes.stream().map(rope -> this.worldPosition.offset(rope.way)).toList();
    }

    public List<Rope> ropes() {
        return Collections.unmodifiableList(this.ropes);
    }

    public boolean leadsTo(BlockPos other) {
        BlockPos way = other.subtract(this.worldPosition);
        return this.ropes.stream().anyMatch(rope -> rope.way.equals(way));
    }

    boolean isFull() {
        return this.ropes.size() >= this.most;
    }

    public void tie(RopeEnd other, ItemStack item) {
        this.ropes.add(new Rope(other.worldPosition.subtract(this.worldPosition), item.copyWithCount(1)));
        other.ropes.add(new Rope(this.worldPosition.subtract(other.worldPosition), item.copyWithCount(1)));
        changed();
        other.changed();
    }

    /**
     * Its ropes fall down when the post goes, and the other posts let go of them. A rope to a post that isn't loaded stays there, and falls down in
     * {@link #check}: only one of the two may drop it.
     */
    public void untieAll(ServerLevel level) {
        check(level);
        for (Rope rope : this.ropes) {
            BlockPos pos = this.worldPosition.offset(rope.way);
            if (BlockNetworks.loadedChunk(level, pos) != null && level.getBlockEntity(pos) instanceof RopeEnd other) {
                other.ropes.removeIf(back -> back.way.equals(this.worldPosition.subtract(pos)));
                other.changed();
                Block.popResource(level, this.worldPosition, rope.item.copy());
            }
        }
        this.ropes.clear();
    }

    /** Drops ropes whose other post has gone while this one wasn't loaded. */
    public void check(ServerLevel level) {
        List<Rope> loose = this.ropes.stream().filter(rope -> BlockNetworks.loadedChunk(level, this.worldPosition.offset(rope.way)) != null
                && !(level.getBlockEntity(this.worldPosition.offset(rope.way)) instanceof RopeEnd other && other.leadsTo(this.worldPosition))).toList();
        if (!loose.isEmpty()) {
            this.ropes.removeAll(loose);
            loose.forEach(rope -> Block.popResource(level, this.worldPosition, rope.item.copy()));
            changed();
        }
    }

    private void changed() {
        setChanged();
        ropesChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (Rope rope : this.ropes) {
            CompoundTag one = new CompoundTag();
            one.putLong("way", rope.way.asLong());
            one.put("item", rope.item.save(registries));
            list.add(one);
        }
        tag.put("ropes", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.ropes.clear();
        for (Tag rope : tag.getList("ropes", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) rope;
            this.ropes.add(new Rope(BlockPos.of(one.getLong("way")), ItemStack.parseOptional(registries, one.getCompound("item"))));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
