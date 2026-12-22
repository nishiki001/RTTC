package io.github.nishiki001.rttc.content.bronze;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The pot inside a {@link CrucibleBlock crucible}: a hollow iron cube, open at the top. */
public class CrucibleLiningBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), box(2, 2, 2, 14, 16, 14), BooleanOp.ONLY_FIRST);

    public CrucibleLiningBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
