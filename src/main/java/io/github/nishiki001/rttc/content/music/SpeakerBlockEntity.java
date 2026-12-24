package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers what it plays, so that nothing else can play on it. Never ticks. */
public class SpeakerBlockEntity extends BlockEntity {
    /** How far away that is, or null. */
    @Nullable
    private BlockPos offset;

    public SpeakerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPEAKER.get(), pos, state);
    }

    void listenTo(BlockPos source) {
        this.offset = source.subtract(this.worldPosition);
        setChanged();
    }

    boolean listensTo(BlockPos source) {
        return source.subtract(this.worldPosition).equals(this.offset);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.offset != null) {
            tag.putLong("source", this.offset.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.offset = tag.contains("source") ? BlockPos.of(tag.getLong("source")) : null;
    }
}
