package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the one log sitting on a work stump; synced to clients so the renderer can draw it. */
public class WorkStumpBlockEntity extends BlockEntity {
    /** Planks per log on the stump; the hand-crafting recipe gives 4. */
    public static final int PLANKS_PER_LOG = 6;
    private ItemStack log = ItemStack.EMPTY;

    public WorkStumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORK_STUMP.get(), pos, state);
    }

    public boolean isEmpty() {
        return this.log.isEmpty();
    }

    public ItemStack getLog() {
        return this.log;
    }

    public void setLog(ItemStack log) {
        this.log = log;
        changed();
    }

    public ItemStack takeLog() {
        ItemStack out = this.log;
        this.log = ItemStack.EMPTY;
        changed();
        return out;
    }

    /**
     * Splits the log: uses the log's own crafting recipe (log -> planks, so modded woods work) and scales it to
     * {@link #PLANKS_PER_LOG}. Returns EMPTY and keeps the log if there is no planks recipe.
     */
    public ItemStack split(Level level) {
        ItemStack planks = level.getRecipeManager()
                .getRecipesFor(RecipeType.CRAFTING, CraftingInput.of(1, 1, List.of(this.log.copyWithCount(1))), level)
                .stream()
                .map(r -> r.value().assemble(CraftingInput.of(1, 1, List.of(this.log.copyWithCount(1))), level.registryAccess()))
                .filter(s -> s.is(ItemTags.PLANKS))
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (planks.isEmpty()) {
            return ItemStack.EMPTY;
        }
        takeLog();
        return planks.copyWithCount(PLANKS_PER_LOG);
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
        if (!this.log.isEmpty()) {
            tag.put("log", this.log.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.log = tag.contains("log") ? ItemStack.parseOptional(registries, tag.getCompound("log")) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
