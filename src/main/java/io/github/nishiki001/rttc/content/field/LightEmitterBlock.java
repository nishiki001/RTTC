package io.github.nishiki001.rttc.content.field;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Lays {@link LightBlock}s in front of it. A bridge is level and wants a redstone signal; a curtain goes any way, and a signal opens it. */
public class LightEmitterBlock extends DirectionalBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final Supplier<LightBlock> light;
    private final boolean bridge;

    public LightEmitterBlock(Supplier<LightBlock> light, boolean bridge, Properties properties) {
        super(properties);
        this.light = light;
        this.bridge = bridge;
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<LightEmitterBlock> codec() {
        return simpleCodec(properties -> new LightEmitterBlock(this.light, this.bridge, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    boolean lights(BlockState state, LightBlock which) {
        return state.getValue(LIT) && which == this.light.get();
    }

    /** A bridge leads away from whoever builds it, a curtain away from what it hangs on. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, this.bridge ? context.getHorizontalDirection() : context.getClickedFace()).setValue(LIT, isOn(context.getLevel(), context.getClickedPos()));
    }

    private boolean isOn(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) == this.bridge;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (state.getValue(LIT)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block from, BlockPos fromPos, boolean movedByPiston) {
        boolean on = isOn(level, pos);
        if (!level.isClientSide && on != state.getValue(LIT)) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, on));
            level.playSound(null, pos, on ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.4F, 1.8F);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (direction == state.getValue(FACING) && state.getValue(LIT) && neighbour.isAir()) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && !(this.bridge && state.getValue(FACING).getAxis().isVertical())) { // a wrench can point it up
            LightBlock.lay(level, pos.relative(state.getValue(FACING)), this.light.get(), state.getValue(FACING), 1);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
