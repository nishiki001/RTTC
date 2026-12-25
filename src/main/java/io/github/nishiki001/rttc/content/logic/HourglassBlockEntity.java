package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Knows when it was turned and how much sand was at the top then. The rest follows from the time, also while nobody is near. */
public class HourglassBlockEntity extends BlockEntity {
    /** How long all of the sand takes, in seconds. */
    static final int[] SECONDS = {10, 30, 60, 300, 600, 1200};
    private static final int TICKS = 20, MINUTE = 60, SIGNALS = 15;

    private int size = 1;
    private long turned;
    /** Ticks of sand at the top when it was turned. */
    private int sand;

    public HourglassBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOURGLASS.get(), pos, state);
    }

    private int length() {
        return SECONDS[this.size] * TICKS;
    }

    private long since() {
        return this.level.getGameTime() - this.turned;
    }

    /** In ticks. */
    int left() {
        return (int) Mth.clamp(this.sand - since(), 0, this.sand);
    }

    /** From 0 to 1. */
    public float top(float partialTick) {
        return Mth.clamp((this.sand - since() - partialTick) / length(), 0, 1);
    }

    public boolean isRunning() {
        return left() > 0;
    }

    /** In ticks, for the client: since somebody turned it. */
    public float sinceTurned(float partialTick) {
        return this.sand == 0 ? Float.MAX_VALUE : since() + partialTick;
    }

    int signal() {
        return Mth.ceil((float) left() * SIGNALS / length());
    }

    /** What was at the bottom is at the top now. */
    void turn(ServerLevel level) {
        start(level, length() - left());
        level.playSound(null, this.worldPosition, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 1, 1.3F);
    }

    /** With the next amount of sand, which lies at the bottom. */
    void refill(ServerLevel level) {
        this.size = (this.size + 1) % SECONDS.length;
        start(level, 0);
        level.playSound(null, this.worldPosition, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 1, 1.3F);
    }

    private void start(ServerLevel level, int sand) {
        this.sand = sand;
        this.turned = level.getGameTime();
        HourglassBlock.light(level, this.worldPosition, false);
        level.getBlockTicks().clearArea(new BoundingBox(this.worldPosition)); // that was for the sand before
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        tellComparators(level);
        if (sand > 0) {
            next(level);
        }
    }

    /** A bit of the sand is through, or all of it. */
    void run(ServerLevel level) {
        tellComparators(level);
        if (isRunning()) {
            next(level);
        } else if (this.sand > 0) {
            HourglassBlock.light(level, this.worldPosition, true);
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1, 1);
        }
    }

    /** Only when a comparator would see a difference. */
    private void next(ServerLevel level) {
        int left = left();
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), left - (signal() - 1) * length() / SIGNALS);
    }

    private void tellComparators(ServerLevel level) {
        setChanged();
        level.updateNeighbourForOutputSignal(this.worldPosition, getBlockState().getBlock());
    }

    Component describe() {
        return isRunning() ? Component.translatable("message.rttc.hourglass.left", time(Mth.positiveCeilDiv(left(), TICKS)), time(SECONDS[this.size]))
                : Component.translatable("message.rttc.hourglass.still", time(SECONDS[this.size]));
    }

    private static Component time(int seconds) {
        return seconds < MINUTE ? Component.translatable("message.rttc.hourglass.seconds", seconds)
                : seconds % MINUTE == 0 ? Component.translatable("message.rttc.hourglass.minutes", seconds / MINUTE)
                : Component.translatable("message.rttc.hourglass.both", seconds / MINUTE, seconds % MINUTE);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("size", this.size);
        tag.putLong("turned", this.turned);
        tag.putInt("sand", this.sand);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.size = Mth.clamp(tag.getInt("size"), 0, SECONDS.length - 1);
        this.turned = tag.getLong("turned");
        this.sand = Mth.clamp(tag.getInt("sand"), 0, length());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
