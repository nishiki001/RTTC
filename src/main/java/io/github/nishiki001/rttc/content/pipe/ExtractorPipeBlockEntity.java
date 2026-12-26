package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What it takes only goes on into other pipes: never into an inventory next to it, and nothing comes back. */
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
        return pipe((ServerLevel) this.level, side) != null;
    }

    @Override
    protected boolean canEnter(Direction side) {
        return super.canEnter(side) && pipe((ServerLevel) this.level, side) == null;
    }

    private boolean leadsOn(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        if (!hasRoom() || !leadsOn(level)) {
            return false;
        }
        int left = ActuatorBlockEntity.ITEMS << force;
        for (Direction side : Direction.values()) {
            if (left > 0 && ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) == null) {
                left -= ActuatorBlockEntity.moveItems(level, this.worldPosition, this.inventories.at(level, side), entrance(side), this::wants, left, simulate);
            }
        }
        return left < ActuatorBlockEntity.ITEMS << force;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        boolean source = false;
        for (Direction side : Direction.values()) {
            source |= pipe(level, side) == null && this.inventories.at(level, side) != null;
        }
        return !source ? Extractor.noSource() : !leadsOn(level) ? Extractor.noGoal() : null;
    }
}
