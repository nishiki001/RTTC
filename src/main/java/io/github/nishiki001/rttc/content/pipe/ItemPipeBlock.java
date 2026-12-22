package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** Carries items, which can be seen in it. Connects to other pipes and to everything with an inventory. An extractor also pulls items out. */
public class ItemPipeBlock extends PipeShapeBlock implements EntityBlock {
    public ItemPipeBlock(boolean extractor, Properties properties) {
        super(Capabilities.ItemHandler.BLOCK, extractor, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(properties -> new ItemPipeBlock(this.extractor, properties));
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof ItemPipeBlock;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ItemPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.ITEM_PIPE.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((ItemPipeBlockEntity) be).clientTick() : (l, pos, s, be) -> ((ItemPipeBlockEntity) be).serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe) {
            pipe.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
