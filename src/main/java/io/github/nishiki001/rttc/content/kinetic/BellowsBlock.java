package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Makes the fire in front of it hotter. The model is the lower board and the nozzle; the rest moves and is drawn by a renderer. */
public class BellowsBlock extends FacingMachineBlock {
    public static final BooleanProperty BLOWING = BooleanProperty.create("blowing");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    public BellowsBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BLOWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BLOWING);
    }

    /** The nozzle points at the block it is placed against, like a hopper, but away from a shaft. Otherwise it points where the player looks. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isVertical()) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }
        BlockState against = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
        return defaultBlockState().setValue(FACING, against.getBlock() instanceof KineticPart ? face : face.getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BellowsBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((BellowsBlockEntity) be).clientTick() : (l, pos, s, be) -> ((BellowsBlockEntity) be).serverTick();
    }
}
