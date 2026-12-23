package io.github.nishiki001.rttc.content.drinks;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** What is on the table. */
public class LaidTableBlockEntity extends BlockEntity {
    /** West and east at the north side, then at the south side. */
    public static final int PLACES = 4;
    private final NonNullList<ItemStack> items = NonNullList.withSize(PLACES, ItemStack.EMPTY);

    public LaidTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAID_TABLE.get(), pos, state);
    }

    public ItemStack get(int place) {
        return this.items.get(place);
    }

    boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    /** Returns what was there. */
    ItemStack set(int place, ItemStack stack) {
        ItemStack before = this.items.set(place, stack);
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        return before;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.clear(); // empty places aren't in the tag
        ContainerHelper.loadAllItems(tag, this.items, registries);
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
