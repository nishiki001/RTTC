package io.github.nishiki001.rttc.content.oil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Eight of them stand on a diesel engine, which moves their valves. */
public class EngineCylinderBlock extends Block {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 14, 15);

    public EngineCylinderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
