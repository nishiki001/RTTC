package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers what it saw last, for as long as the other block isn't loaded. */
public class DisplayBoardBlockEntity extends BlockEntity {
    /** Of {@link #percent()}. */
    public static final int NOTHING = -1;
    private static final String AWAY = "away";

    /** Where the other block is from here, or null for the one behind. */
    @Nullable
    private BlockPos away;
    private int percent = NOTHING;
    private String big = "--";
    private Block block = Blocks.AIR;

    public DisplayBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISPLAY_BOARD.get(), pos, state);
    }

    BlockPos target() {
        return this.away == null ? this.worldPosition.relative(getBlockState().getValue(HangingBlock.FACING).getOpposite()) : this.worldPosition.offset(this.away);
    }

    public int percent() {
        return this.percent;
    }

    /** The big text: the percentage, if the block has nothing better. */
    public String big() {
        return this.big;
    }

    /** What is measured, for its name. */
    public Block block() {
        return this.block;
    }

    /** Keeps the last value while the other block isn't loaded. */
    void look(ServerLevel level) {
        BlockPos target = target();
        if (BlockNetworks.loadedChunk(level, target) == null) {
            return;
        }
        Reading reading = Reading.of(level, target);
        int percent = reading == null ? NOTHING : (int) Math.round(reading.part() * 100);
        String big = reading == null ? "--" : reading.big();
        Block block = level.getBlockState(target).getBlock();
        if (percent != this.percent || !big.equals(this.big) || block != this.block) {
            this.percent = percent;
            this.big = big;
            this.block = block;
            setChanged();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        GlobalPos link = components.get(ModDataComponents.LINK);
        if (link != null) {
            this.away = link.pos().subtract(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.away != null) {
            tag.putLong(AWAY, this.away.asLong());
        }
        tag.putInt("percent", this.percent);
        tag.putString("big", this.big);
        tag.putString("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.away = tag.contains(AWAY) ? BlockPos.of(tag.getLong(AWAY)) : null;
        if (tag.contains("block")) {
            this.percent = tag.getInt("percent");
            this.big = tag.contains("big") ? tag.getString("big") : this.percent == NOTHING ? "--" : this.percent + "%";
            this.block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(tag.getString("block")));
        }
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
