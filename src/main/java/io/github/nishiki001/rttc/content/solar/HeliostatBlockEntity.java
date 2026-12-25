package io.github.nishiki001.rttc.content.solar;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Doesn't tick. The tower looks for it and tells it where to shine. */
public class HeliostatBlockEntity extends BlockEntity implements Described {
    @Nullable
    private BlockPos tower;
    /** The top of that tower, also on the client. */
    @Nullable
    private BlockPos target;

    public HeliostatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HELIOSTAT.get(), pos, state);
    }

    @Nullable
    public BlockPos target() {
        return this.target;
    }

    boolean shinesAt(BlockPos tower) {
        return tower.equals(this.tower);
    }

    /** Whether no tower that is there and loaded has it. */
    boolean isFree(ServerLevel level) {
        return this.tower == null || !level.isLoaded(this.tower) || !(level.getBlockEntity(this.tower) instanceof SolarTowerBlockEntity);
    }

    /** Not saved: the tower finds it again. */
    void follow(@Nullable SolarTowerBlockEntity tower) {
        this.tower = tower == null ? null : tower.getBlockPos();
        this.target = tower == null ? null : tower.receiver();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel) {
            this.level.getData(ModAttachments.HELIOSTATS).add(this.worldPosition);
        }
    }

    @Override
    public void setRemoved() { // also when the chunk unloads
        if (this.level instanceof ServerLevel) {
            this.level.getData(ModAttachments.HELIOSTATS).remove(this.worldPosition);
        }
        super.setRemoved();
    }

    @Override
    public Component describe() {
        return this.target == null ? Component.translatable("message.rttc.heliostat.no_tower", SolarTowerBlockEntity.RANGE)
                : Component.translatable("message.rttc.heliostat.running", this.target.getX(), this.target.getZ());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.target = tag.contains("target") ? BlockPos.of(tag.getLong("target")) : null; // only in what the client gets
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (this.target != null) {
            tag.putLong("target", this.target.asLong());
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
