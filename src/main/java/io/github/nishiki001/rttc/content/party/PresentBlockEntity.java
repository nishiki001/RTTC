package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** What is in a present. Its name and who it is from are ordinary components, which vanilla keeps for it. Clients are told nothing. */
public class PresentBlockEntity extends BlockEntity {
    private ItemStack content = ItemStack.EMPTY;

    public PresentBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRESENT.get(), pos, state);
    }

    @Nullable
    Component goesTo() {
        return components().get(DataComponents.CUSTOM_NAME);
    }

    ItemStack take() {
        ItemStack content = this.content;
        this.content = ItemStack.EMPTY;
        setChanged();
        return content;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput from) {
        super.applyImplicitComponents(from);
        this.content = from.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.content.isEmpty()) {
            components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(this.content)));
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("content");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.content.isEmpty()) {
            tag.put("content", this.content.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.content = ItemStack.parseOptional(registries, tag.getCompound("content"));
    }
}
