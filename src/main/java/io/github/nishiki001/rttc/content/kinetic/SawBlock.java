package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cuts logs into more planks than a crafting table does. */
public class SawBlock extends ProcessorBlock {
    private static final VoxelShape COLLISION = Block.box(0, 0, 0, 16, 15.9, 16);

    public SawBlock(Properties properties) {
        super(properties);
    }

    /** Not quite full, or the blade would be lit as if it were inside the block next to it. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SawBlockEntity(pos, state);
    }
}
