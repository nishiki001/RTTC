package io.github.nishiki001.rttc.content.export;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A cup for a good customer. Nobody can make one. */
public class TrophyBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(box(4, 0, 4, 12, 3, 12), box(3, 3, 4, 13, 14, 12));

    public TrophyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
