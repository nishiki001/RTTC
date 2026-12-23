package io.github.nishiki001.rttc.content.launch;

import io.github.nishiki001.rttc.machine.TurnableBlock;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Launching;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Throws everything that comes onto it the way it points. */
public class LaunchPadBlock extends TurnableBlock {
    public static final int STRONGEST = 4;
    public static final IntegerProperty STRENGTH = IntegerProperty.create("strength", 1, STRONGEST);
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 4, 16);
    /** In blocks a tick: forward and up, for each step of strength, and up in any case. */
    private static final double FORWARD = 0.55, UP = 0.12, LEAST_UP = 0.45;
    /** Ticks until it throws again. A player's own game needs a moment to hear that they fly. */
    private static final int REST = 10;

    public LaunchPadBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(STRENGTH, 2));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(LaunchPadBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STRENGTH);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && isOn(entity, pos) && !level.getBlockTicks().hasScheduledTick(pos, this) && !level.hasNeighborSignal(pos)) {
            List<Entity> riders = level.getEntities((Entity) null, new AABB(pos), e -> isOn(e, pos));
            riders.forEach(rider -> Launching.launch(rider, motion(state)));
            server.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5F, 1.4F);
            server.scheduleTick(pos, this, REST);
        }
    }

    /** Nothing to do: as long as this is due, the pad rests. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {}

    private static boolean isOn(Entity entity, BlockPos pos) {
        return entity.onGround() && !entity.isPassenger() && !entity.isSpectator() && !entity.isSteppingCarefully() && entity.blockPosition().equals(pos);
    }

    static Vec3 motion(BlockState state) {
        int strength = state.getValue(STRENGTH);
        return Vec3.atLowerCornerOf(state.getValue(FACING).getNormal()).scale(FORWARD * strength).add(0, LEAST_UP + UP * strength, 0);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            BlockState next = state.cycle(STRENGTH);
            level.setBlock(pos, next, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.5F + 0.1F * next.getValue(STRENGTH));
            player.displayClientMessage(Component.translatable("message.rttc.launch_pad.strength", next.getValue(STRENGTH), STRONGEST), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
