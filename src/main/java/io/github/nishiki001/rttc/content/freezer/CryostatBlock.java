package io.github.nishiki001.rttc.content.freezer;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** A piece of superconducting cable in a bath of liquid nitrogen. The cable goes in at one end and out at the other; pipes connect to the other sides. */
public class CryostatBlock extends CableBlock implements EntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    public CryostatBlock(Properties properties) {
        super(true, ElectricPort.SUPERCONDUCTING, properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    public boolean takesCovers() {
        return false;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(CryostatBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS);
    }

    @Override
    protected boolean hasEnd(BlockState state, Direction side) {
        return side.getAxis() == state.getValue(AXIS);
    }

    /** In line with the most cables, or else the way it was put against something, but not upright. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis face = context.getClickedFace().getAxis(), wanted = face.isVertical() ? context.getHorizontalDirection().getAxis() : face;
        BlockState best = connected(context, defaultBlockState().setValue(AXIS, wanted));
        for (Direction.Axis axis : Direction.Axis.values()) {
            BlockState state = connected(context, defaultBlockState().setValue(AXIS, axis));
            if (ends(state) > ends(best)) {
                best = state;
            }
        }
        return best;
    }

    private static long ends(BlockState state) {
        return PipeBlock.PROPERTY_BY_DIRECTION.values().stream().filter(state::getValue).count();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CryostatBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((CryostatBlockEntity) be).serverTick();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
