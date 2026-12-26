package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ChoosingPipeBlockEntity extends ExtractorPipeBlockEntity implements Panelled {
    private static final int WANTED = 9;
    /** Pictures of what it takes; without any it takes everything. */
    final ItemStackHandler wanted = new ItemStackHandler(WANTED) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public ChoosingPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHOOSING_PIPE.get(), pos, state);
    }

    @Override
    protected boolean wants(ItemStack stack) {
        return SortingCardItem.lets(this.wanted, stack);
    }

    @Override
    public void panel(Panel panel) {
        panel.pictures(this.wanted, Component.translatable("gui.rttc.robot_arm.wanted"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("wanted", this.wanted.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("wanted")) { // not in what clients are sent
            this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        }
    }
}
