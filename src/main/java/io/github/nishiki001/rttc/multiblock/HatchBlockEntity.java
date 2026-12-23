package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.network.BlockNetworks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Remembers which controller it belongs to. Holds nothing and never ticks. T is what is behind it. */
public abstract class HatchBlockEntity<T> extends BlockEntity {
    @Nullable
    protected BlockPos controller;

    protected HatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    protected abstract T behind(HatchedMultiblock machine);

    /** For controllers that know where their hatches are. The first one keeps it. */
    public void claim(ServerLevel level, BlockPos controller) {
        if (this.controller == null || at(level, this.controller) == null) {
            this.controller = controller;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.controller != null) {
            tag.putLong("controller", this.controller.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.controller = tag.contains("controller") ? BlockPos.of(tag.getLong("controller")) : null;
    }

    /** What the controller at this place has for this hatch; null if there is none, or it isn't its hatch. Loads no chunk. */
    @Nullable
    protected T at(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockState(pos).hasBlockEntity() && chunk.getBlockEntity(pos) instanceof HatchedMultiblock machine ? behind(machine) : null;
    }
}
