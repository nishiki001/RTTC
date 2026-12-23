package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

/** Does something with the one block in front of it. Shafts connect to the four sides in between; the back is for items. */
public abstract class ArmBlock extends DirectionalMachineBlock {
    protected ArmBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side.getAxis() != state.getValue(FACING).getAxis();
    }

    /** With its front to the player, like a dispenser. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }
}
