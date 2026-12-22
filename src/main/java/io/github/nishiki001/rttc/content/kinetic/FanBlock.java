package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;

/** Blows away items, animals, monsters and players. While it stands still nothing ticks. */
public class FanBlock extends DirectionalMachineBlock {
    /** In Nm. */
    public static final int POWER = 300;

    public FanBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SPEED, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SPEED);
    }

    @Override
    public int load() {
        return POWER;
    }

    /** Blowing at the player, like a dispenser. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FanBlockEntity(pos, state);
    }

    /** Asked again whenever the state changes. The client moves its own player, so both sides blow. */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return state.getValue(TURNING) ? (l, pos, s, be) -> ((FanBlockEntity) be).blow() : null;
    }
}
