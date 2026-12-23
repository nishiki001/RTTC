package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What it takes only goes on into other pipes: never into an inventory next to it, and nothing comes back. */
public class ExtractorPipeBlockEntity extends ItemPipeBlockEntity implements Extractor {
    public ExtractorPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXTRACTOR_PIPE.get(), pos, state);
    }

    @Override
    protected boolean lets(Direction side, ItemStack stack) {
        return pipe((ServerLevel) this.level, side) != null;
    }

    @Override
    protected boolean canEnter(Direction side) {
        return super.canEnter(side) && pipe((ServerLevel) this.level, side) == null;
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        int left = ActuatorBlockEntity.ITEMS << force;
        for (Direction side : Direction.values()) {
            if (left > 0 && ItemPipeBlock.isConnected(getBlockState(), side) && pipe(level, side) == null) {
                left -= ActuatorBlockEntity.moveItems(level, this.worldPosition, this.inventories.at(level, side), entrance(side), left, simulate);
            }
        }
        return left < ActuatorBlockEntity.ITEMS << force;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        boolean source = false, goal = false;
        for (Direction side : Direction.values()) {
            boolean pipe = pipe(level, side) != null && ItemPipeBlock.isConnected(getBlockState(), side);
            goal |= pipe;
            source |= !pipe && this.inventories.at(level, side) != null;
        }
        return !source ? Extractor.noSource() : !goal ? Extractor.noGoal() : null;
    }
}
