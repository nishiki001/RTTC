package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** One end of a tunnel of plasma: the {@link SpaceElevatorBlock} or its {@link OrbitalDockBlock}. Items go in at the left and come out at the right. */
public abstract class SkyStationBlock extends FacingElectricBlock implements MultiblockController {
    /** While the tunnel is open. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller to the tunnel. */
    public final int radius;

    protected SkyStationBlock(Properties properties, int radius) {
        super(properties);
        this.radius = radius;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    /** The coil that the tunnel stands on. */
    BlockPos middle(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), this.radius);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SkyStationBlockEntity station) {
            station.drop();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
