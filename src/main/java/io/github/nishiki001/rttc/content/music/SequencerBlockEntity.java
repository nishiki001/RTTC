package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

/** Keeps its tune, also as an item, so one can give it to friends. */
public class SequencerBlockEntity extends BlockEntity implements MenuProvider, Speakers.Player {
    private static final float VOLUME = 2;

    private final Speakers speakers = new Speakers(getBlockPos());
    private Tune tune = Tune.EMPTY;
    /** The step whose lights are on, or -1. */
    private int step = -1;

    public SequencerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEQUENCER.get(), pos, state);
    }

    @Override
    public Speakers speakers() {
        return this.speakers;
    }

    Tune tune() {
        return this.tune;
    }

    void setTune(Tune tune) {
        this.tune = tune;
        setChanged();
    }

    boolean isPlaying() {
        return getBlockState().getValue(SequencerBlock.LIT);
    }

    void turnOn(ServerLevel level, boolean on) {
        this.step = -1;
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SequencerBlock.LIT, on));
    }

    boolean isLight(int light) {
        return this.step >= 0 && this.tune.isOn(Tune.TONES + light, this.step);
    }

    private int lights() {
        return (isLight(0) ? 1 : 0) | (isLight(1) ? 2 : 0) | (isLight(2) ? 4 : 0);
    }

    /** One step, and asks for the next one. */
    void play(ServerLevel level) {
        if (!isPlaying()) {
            return;
        }
        long now = level.getGameTime();
        int into = (int) Math.floorMod(now, (long) this.tune.pace());
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), this.tune.pace() - into);
        if (into != 0) {
            return; // the pace has changed
        }
        int lights = lights();
        this.step = Tune.step(now, this.tune.pace());
        if (lights() != lights) {
            level.updateNeighborsAt(this.worldPosition, getBlockState().getBlock());
        }
        SoundEvent sound = null;
        for (int tone = 0; tone < Tune.TONES; tone++) {
            if (this.tune.isOn(tone, this.step)) {
                sound = sound == null ? instrument(level).getSoundEvent().value() : sound;
                SoundEvent note = sound;
                float pitch = Tune.pitch(tone);
                level.playSound(null, this.worldPosition, note, SoundSource.RECORDS, VOLUME, pitch);
                this.speakers.forEach(level, pos -> level.playSound(null, pos, note, SoundSource.RECORDS, VOLUME, pitch));
            }
        }
        if (sound != null) {
            level.sendParticles(ParticleTypes.NOTE, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.2, this.worldPosition.getZ() + 0.5, 0, this.step / (double) Tune.STEPS, 0, 0, 1);
        }
    }

    private NoteBlockInstrument instrument(ServerLevel level) {
        NoteBlockInstrument instrument = level.getBlockState(this.worldPosition.below()).instrument();
        return instrument.worksAboveNoteBlock() ? NoteBlockInstrument.HARP : instrument; // heads are for on top
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SequencerMenu(containerId, this);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.tune.equals(Tune.EMPTY)) {
            components.set(ModDataComponents.TUNE.get(), this.tune);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.tune = components.getOrDefault(ModDataComponents.TUNE.get(), Tune.EMPTY);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("tune");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tune", Tune.CODEC.encodeStart(NbtOps.INSTANCE, this.tune).getOrThrow());
        this.speakers.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tune = Tune.CODEC.parse(NbtOps.INSTANCE, tag.get("tune")).result().orElse(Tune.EMPTY);
        this.speakers.load(tag);
    }
}
