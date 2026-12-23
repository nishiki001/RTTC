package io.github.nishiki001.rttc.content.gauge;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A dial on the side of any block. Its redstone signal is what it shows, or with a mark on the dial, all or nothing. */
public class GaugeBlock extends DirectionalBlock {
    public static final MapCodec<GaugeBlock> CODEC = simpleCodec(GaugeBlock::new);
    /** Where the needle stands. */
    public static final IntegerProperty LEVEL = BlockStateProperties.POWER;
    /** In quarters; 0 is no mark. */
    public static final IntegerProperty MARK = IntegerProperty.create("mark", 0, 4);
    private static final int INTERVAL = 10;
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.NORTH, Block.box(2, 2, 14, 14, 14, 16), Direction.SOUTH, Block.box(2, 2, 0, 14, 14, 2),
            Direction.WEST, Block.box(14, 2, 2, 16, 14, 14), Direction.EAST, Block.box(0, 2, 2, 2, 14, 14),
            Direction.DOWN, Block.box(2, 14, 2, 14, 16, 14), Direction.UP, Block.box(2, 0, 2, 14, 2, 14));

    public GaugeBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LEVEL, 0).setValue(MARK, 0));
    }

    @Override
    protected MapCodec<GaugeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEVEL, MARK);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    private static BlockPos behind(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getClickedFace());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    /** Anything that has a shape will do, or it wouldn't fit most machines. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos behind = behind(state, pos);
        BlockState block = level.getBlockState(behind);
        return !block.canBeReplaced() && !(block.getBlock() instanceof GaugeBlock) && !block.getShape(level, behind).isEmpty();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, INTERVAL);
        BlockPos behind = behind(state, pos);
        if (BlockNetworks.loadedChunk(level, behind) == null) {
            return;
        }
        Reading reading = Reading.of(level, behind, state.getValue(FACING));
        int value = reading == null ? 0 : Reading.level(reading.part());
        if (value != state.getValue(LEVEL) && level.getBlockState(pos) == state) { // reading a shaft can break it, and the gauge with it
            level.setBlock(pos, state.setValue(LEVEL, value), signal(state) == signal(state.setValue(LEVEL, value)) ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            BlockState marked = state.cycle(MARK);
            int mark = marked.getValue(MARK);
            level.setBlock(pos, marked, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.8F + 0.1F * mark);
            player.displayClientMessage(mark == 0 ? Component.translatable("message.rttc.gauge.no_mark") : Component.translatable("message.rttc.gauge.mark", mark * 25), true);
        } else {
            Reading reading = Reading.of(server, behind(state, pos), state.getValue(FACING));
            player.displayClientMessage(reading == null ? Component.translatable("message.rttc.gauge.nothing") : reading.text(), true);
        }
        return InteractionResult.CONSUME;
    }

    private static int signal(BlockState state) {
        int value = state.getValue(LEVEL), mark = state.getValue(MARK);
        return mark == 0 ? value : value >= Reading.level(mark / 4.0) ? Reading.FULL : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** Not for what it hangs on, or it would switch off many a machine. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == state.getValue(FACING) ? 0 : signal(state);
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
