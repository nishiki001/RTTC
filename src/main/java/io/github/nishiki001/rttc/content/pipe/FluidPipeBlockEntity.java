package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/** Only for the eye: what flowed through the pipe a moment ago. It holds nothing, never ticks and isn't saved. */
public class FluidPipeBlockEntity extends BlockEntity {
    private FluidStack shown = FluidStack.EMPTY;

    public FluidPipeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.FLUID_PIPE.get(), pos, state);
    }

    protected FluidPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidStack shown() {
        return this.shown;
    }

    /** Tells the players only when it is something else. */
    void show(ServerLevel level, FluidStack fluid) {
        if (!FluidStack.isSameFluidSameComponents(this.shown, fluid)) {
            this.shown = fluid;
            level.getChunkSource().blockChanged(this.worldPosition);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("shown", this.shown.saveOptional(registries));
        return tag;
    }

    /** From the update tag. */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.shown = FluidStack.parseOptional(registries, tag.getCompound("shown"));
    }
}
