package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class NeonSignBlockEntity extends BlockEntity {
    private String text = "NEON";
    private DyeColor colour = DyeColor.RED;

    public NeonSignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NEON_SIGN.get(), pos, state);
    }

    /** Whether it said something else before. An anvil doesn't allow more than 50 letters. */
    boolean write(String text) {
        boolean other = !text.equals(this.text);
        this.text = text;
        changed(other);
        return other;
    }

    boolean paint(DyeColor colour) {
        boolean other = colour != this.colour;
        this.colour = colour;
        changed(other);
        return other;
    }

    private void changed(boolean really) {
        if (really) {
            setChanged();
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public String text() {
        return this.text;
    }

    public DyeColor colour() {
        return this.colour;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("text", this.text);
        tag.putString("colour", this.colour.getName());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.text = tag.getString("text");
        this.colour = DyeColor.byName(tag.getString("colour"), DyeColor.RED);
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
