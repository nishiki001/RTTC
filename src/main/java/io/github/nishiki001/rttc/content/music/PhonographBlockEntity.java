package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.ContainerSingleItem;

/** Holds one record. The music itself is vanilla's jukebox player; speakers get the same events. */
public class PhonographBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem, Speakers.Player {
    private ItemStack record = ItemStack.EMPTY;
    /** Whether a signal keeps it quiet; null if it has to look again. */
    @Nullable
    private Boolean off;
    private final JukeboxSongPlayer player = new JukeboxSongPlayer(this::setChanged, getBlockPos());
    private final Speakers speakers = new Speakers(getBlockPos());

    public PhonographBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PHONOGRAPH.get(), pos, state);
    }

    /** Only while there is a record. When the chunk comes back, it begins again, because nobody there heard the beginning. */
    void serverTick(ServerLevel level) {
        if (this.off == null) {
            this.off = level.hasNeighborSignal(this.worldPosition);
        }
        if (this.off) {
            stop();
        } else if (!this.player.isPlaying()) {
            JukeboxSong.fromStack(level.registryAccess(), this.record).ifPresent(song -> play(level, song));
        }
        this.player.tick(level, getBlockState());
    }

    private void play(ServerLevel level, Holder<JukeboxSong> song) {
        this.player.play(level, song);
        int id = level.registryAccess().registryOrThrow(Registries.JUKEBOX_SONG).getId(song.value());
        this.speakers.forEach(level, pos -> level.levelEvent(LevelEvent.SOUND_PLAY_JUKEBOX_SONG, pos, id));
    }

    private void stop() {
        if (isPlaying() && this.level instanceof ServerLevel level) {
            this.player.stop(level, getBlockState());
            this.speakers.forEach(level, pos -> level.levelEvent(LevelEvent.SOUND_STOP_JUKEBOX_SONG, pos, 0));
        }
    }

    void lookForSignal() {
        this.off = null;
    }

    @Override
    public Speakers speakers() {
        return this.speakers;
    }

    /** From the beginning, so that all of them play the same. */
    @Override
    public void joined(ServerLevel level) {
        stop();
    }

    boolean isPlaying() {
        return this.player.isPlaying();
    }

    int signal() {
        return JukeboxSong.fromStack(this.level.registryAccess(), this.record).map(Holder::value).map(JukeboxSong::comparatorOutput).orElse(0);
    }

    void dropRecord() {
        stop();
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
            stop();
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
        this.speakers.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.record = ItemStack.parseOptional(registries, tag.getCompound("record"));
        this.speakers.load(tag);
    }
}
