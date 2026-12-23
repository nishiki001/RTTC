package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.ContainerSingleItem;

/** Holds one record. The music itself is vanilla's jukebox player. */
public class PhonographBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {
    private ItemStack record = ItemStack.EMPTY;
    private final JukeboxSongPlayer player = new JukeboxSongPlayer(this::setChanged, getBlockPos());

    public PhonographBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PHONOGRAPH.get(), pos, state);
    }

    /** Only while there is a record. When the chunk comes back, it begins again, because nobody there heard the beginning. */
    void serverTick(ServerLevel level) {
        boolean off = level.hasNeighborSignal(this.worldPosition);
        if (off) {
            this.player.stop(level, getBlockState());
        } else if (!this.player.isPlaying()) {
            JukeboxSong.fromStack(level.registryAccess(), this.record).ifPresent(song -> this.player.play(level, song));
        }
        this.player.tick(level, getBlockState());
    }

    boolean isPlaying() {
        return this.player.isPlaying();
    }

    int signal() {
        return JukeboxSong.fromStack(this.level.registryAccess(), this.record).map(Holder::value).map(JukeboxSong::comparatorOutput).orElse(0);
    }

    void dropRecord() {
        this.player.stop(this.level, getBlockState());
        Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.record);
        this.record = ItemStack.EMPTY;
    }

    @Override
    public ItemStack getTheItem() {
        return this.record;
    }

    @Override
    public void setTheItem(ItemStack stack) {
        this.record = stack;
        if (this.level != null && !this.level.isClientSide) {
            this.player.stop(this.level, getBlockState());
            this.level.setBlock(this.worldPosition, getBlockState().setValue(PhonographBlock.HAS_RECORD, !stack.isEmpty()), Block.UPDATE_CLIENTS);
            setChanged();
        }
    }

    @Override
    public ItemStack splitTheItem(int amount) {
        ItemStack taken = this.record;
        setTheItem(ItemStack.EMPTY);
        return taken;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public BlockEntity getContainerBlockEntity() {
        return this;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return this.record.isEmpty() && stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("record", this.record.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.record = ItemStack.parseOptional(registries, tag.getCompound("record"));
    }
}
