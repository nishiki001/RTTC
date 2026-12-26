package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** What it takes goes on into other pipes, and nothing comes back. Without any it goes straight into the inventory that it touches. */
public class ExtractorPipeBlockEntity extends ItemPipeBlockEntity implements Extractor {
    public ExtractorPipeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.EXTRACTOR_PIPE.get(), pos, state);
    }

    protected ExtractorPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Whether it takes such items. */
    protected boolean wants(ItemStack stack) {
        return true;
    }

    @Override
    protected boolean lets(Direction side, ItemStack stack) {
        ServerLevel level = (ServerLevel) this.level;
        return pipe(level, side) != null || side != getBlockState().getValue(SourceSide.SIDE) && !leadsToPipe(level);
    }

    @Override
    protected boolean canEnter(Direction side) {
        return super.canEnter(side) && pipe((ServerLevel) this.level, side) == null;
    }

    @Nullable
    private IItemHandler source(ServerLevel level) {
        Direction side = getBlockState().getValue(SourceSide.SIDE);
        return ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) == null ? this.inventories.at(level, side) : null;
    }

    private boolean leadsToPipe(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) != null) {
                return true;
            }
        }
        return false;
    }

    private boolean leadsOn(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (side != getBlockState().getValue(SourceSide.SIDE) && ItemPipeBlock.isConnected(getBlockState(), side) && this.inventories.at(level, side) != null) {
                return true;
            }
        }
        return leadsToPipe(level);
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        if (!hasRoom() || !leadsOn(level)) {
            return false;
        }
        Direction side = getBlockState().getValue(SourceSide.SIDE);
        return ActuatorBlockEntity.moveItems(level, this.worldPosition, source(level), entrance(side), this::wants, ActuatorBlockEntity.ITEMS << force, simulate) > 0;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        return source(level) == null ? Extractor.noSource() : !leadsOn(level) ? Extractor.noGoal() : null;
    }
}
