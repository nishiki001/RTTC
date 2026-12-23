package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Knows the posts that ropes lead to; each of them knows this one, too. */
public class ZipPostBlockEntity extends BlockEntity {
    static final int MOST = 4;
    /** Where the others are from here, so that a structure can be moved. */
    private final List<BlockPos> ropes = new ArrayList<>();

    public ZipPostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ZIP_POST.get(), pos, state);
    }

    /** The posts at the other ends. */
    public List<BlockPos> others() {
        return this.ropes.stream().map(this.worldPosition::offset).toList();
    }

    boolean leadsTo(BlockPos other) {
        return this.ropes.contains(other.subtract(this.worldPosition));
    }

    boolean isFull() {
        return this.ropes.size() >= MOST;
    }

    void tie(ZipPostBlockEntity other) {
        this.ropes.add(other.worldPosition.subtract(this.worldPosition));
        other.ropes.add(this.worldPosition.subtract(other.worldPosition));
        changed();
        other.changed();
    }

    /**
     * Its ropes fall down when the post goes, and the other posts let go of them. A rope to a post that isn't loaded stays there, and falls down in
     * {@link #check}: only one of the two may drop it.
     */
    void untieAll(ServerLevel level) {
        check(level);
        for (BlockPos pos : others()) {
            if (BlockNetworks.loadedChunk(level, pos) != null && level.getBlockEntity(pos) instanceof ZipPostBlockEntity other) {
                other.ropes.remove(this.worldPosition.subtract(pos));
                other.changed();
                drop(level, 1);
            }
        }
        this.ropes.clear();
    }

    /** Drops ropes whose other post has gone while this one wasn't loaded. */
    void check(ServerLevel level) {
        int before = this.ropes.size();
        this.ropes.removeIf(way -> BlockNetworks.loadedChunk(level, this.worldPosition.offset(way)) != null
                && !(level.getBlockEntity(this.worldPosition.offset(way)) instanceof ZipPostBlockEntity other && other.leadsTo(this.worldPosition)));
        if (this.ropes.size() < before) {
            drop(level, before - this.ropes.size());
            changed();
        }
    }

    private void drop(ServerLevel level, int ropes) {
        Block.popResource(level, this.worldPosition, new ItemStack(ModItems.ZIP_ROPE.get(), ropes));
    }

    private void changed() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLongArray("ropes", this.ropes.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.ropes.clear();
        for (long way : tag.getLongArray("ropes")) {
            this.ropes.add(BlockPos.of(way));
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
