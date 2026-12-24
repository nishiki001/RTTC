package io.github.nishiki001.rttc.content.telescope;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The sun and what goes around it, drawn by the client from the time alone. With a signal it runs fast. */
public class OrreryBlock extends Block implements EntityBlock, Described.ByPlace {
    public static final MapCodec<OrreryBlock> CODEC = simpleCodec(OrreryBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Days from one full moon to the next. The first day of a world is one. */
    static final int MONTH = 8;
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 16, 13);

    public OrreryBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<OrreryBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moved) {
        if (!level.isClientSide && level.hasNeighborSignal(pos) != state.getValue(POWERED)) {
            level.setBlock(pos, state.cycle(POWERED), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(describe(server, pos), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        long day = Math.floorDiv(level.getDayTime(), (long) Level.TICKS_PER_DAY);
        int left = untilFullMoon(day);
        return left == 0 ? Component.translatable("message.rttc.orrery.full", day + 1) : Component.translatable("message.rttc.orrery.days", day + 1, left);
    }

    /** In days; 0 on the day itself. */
    static int untilFullMoon(long day) {
        return (int) Math.floorMod(-day, (long) MONTH);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OrreryBlockEntity(pos, state);
    }
}
