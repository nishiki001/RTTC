package io.github.nishiki001.rttc.content.desk;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;

/** From a {@link StoreDeskBlock} to its {@link StorageInterfaceBlock interfaces}. Does nothing by itself: the desk follows it when somebody looks. */
public class StorageCableBlock extends PipeShapeBlock {
    public StorageCableBlock(Properties properties) {
        super(2, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(StorageCableBlock::new);
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof StorageCableBlock;
    }

    @Override
    protected boolean reaches(Level level, BlockState next, BlockPos pos, Direction side) {
        return isEnd(next);
    }

    static boolean isEnd(BlockState state) {
        return state.getBlock() instanceof StoreDeskBlock || state.getBlock() instanceof StorageInterfaceBlock;
    }
}
