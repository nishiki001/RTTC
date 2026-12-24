package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Drops of wax go up and down in it. They are an animated texture, so that a hundred of these cost nothing. */
public class LavaLampBlock extends TableLampBlock {
    private static final VoxelShape SHAPE = box(5, 0, 5, 11, 15, 11);

    public LavaLampBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TableLampBlock> codec() {
        return simpleCodec(LavaLampBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
