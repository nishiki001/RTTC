package io.github.nishiki001.rttc.electric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Shows the liquid nitrogen around the alloy as long as it is cold enough. A cryostat fills it, and each piece looks now and then whether it has become too warm. */
public class SuperconductingCableBlock extends CableBlock {
    public static final BooleanProperty COLD = BooleanProperty.create("cold");
    private static final int LOOK = 100;

    public SuperconductingCableBlock(Properties properties) {
        super(true, ElectricPort.SUPERCONDUCTING, properties);
        registerDefaultState(defaultBlockState().setValue(COLD, false));
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(SuperconductingCableBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLD);
    }

    void fill(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(COLD)) {
            level.setBlock(pos, state.setValue(COLD, true), UPDATE_CLIENTS);
            level.scheduleTick(pos, this, LOOK);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ElectricNetwork network = state.getValue(COLD) ? ElectricNetworks.at(level, pos) : null;
        if (network != null && !network.isWarm()) {
            level.scheduleTick(pos, this, LOOK);
        } else if (state.getValue(COLD)) {
            level.setBlock(pos, state.setValue(COLD, false), UPDATE_CLIENTS);
        }
    }

    /** The cable is the same whether one sees nitrogen in it or not. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this) || oldState.setValue(COLD, state.getValue(COLD)) != state) {
            super.onPlace(state, level, pos, oldState, movedByPiston);
        }
    }
}
