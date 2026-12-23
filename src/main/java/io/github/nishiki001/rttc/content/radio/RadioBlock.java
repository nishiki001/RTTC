package io.github.nishiki001.rttc.content.radio;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Carries a redstone signal through the air: either it sends what it gets, or it gives what others send on the same three colours. */
public class RadioBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<RadioBlock> CODEC = simpleCodec(RadioBlock::new);
    public static final BooleanProperty SENDS = BooleanProperty.create("sends");
    /** What it sends or gives. */
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final int KNOBS = 3;
    private static final VoxelShape ALONG_Z = Block.box(1, 0, 4, 15, 10, 12), ALONG_X = Block.box(4, 0, 1, 12, 10, 15);

    public RadioBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SENDS, true).setValue(POWER, 0));
    }

    @Override
    protected MapCodec<RadioBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SENDS, POWER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_Z : ALONG_X;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadioBlockEntity(pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (level instanceof ServerLevel server && state.getValue(SENDS)) {
            update(state, server, pos);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        update(state, level, pos);
    }

    private void update(BlockState state, ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof RadioBlockEntity radio)) {
            return;
        }
        boolean sends = state.getValue(SENDS);
        int power = sends ? level.getBestNeighborSignal(pos) : RadioWaves.of(level).strength(radio.frequency());
        if (power != state.getValue(POWER)) {
            level.setBlock(pos, state.setValue(POWER, power), sends ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL);
        }
        if (sends) {
            RadioWaves.of(level).send(level, pos, radio.frequency(), power);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && level instanceof ServerLevel server) { // its block entity may be gone already
            RadioWaves.of(server).remove(server, pos);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    /** A dye on the front turns the knob it points at. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor colour = DyeColor.getColor(stack);
        Direction front = state.getValue(FACING);
        if (colour == null || hit.getDirection() != front || !(level.getBlockEntity(pos) instanceof RadioBlockEntity radio)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int knob = knob(front, hit.getLocation().subtract(Vec3.atLowerCornerOf(pos)));
        if (radio.colour(knob) == colour) {
            return ItemInteractionResult.CONSUME;
        }
        if (level instanceof ServerLevel server) {
            radio.setColour(server, knob, colour);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** From the left, as seen from in front. */
    private static int knob(Direction front, Vec3 at) {
        Direction right = front.getCounterClockWise();
        double along = right.getAxis() == Direction.Axis.X ? at.x : at.z;
        return Mth.clamp((int) ((right.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along : 1 - along) * KNOBS), 0, KNOBS - 1);
    }

    /** An empty hand switches it over, or with sneaking asks. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server) || !(level.getBlockEntity(pos) instanceof RadioBlockEntity radio)) {
            return InteractionResult.SUCCESS;
        }
        if (!player.isShiftKeyDown()) {
            radio.silence(server);
            state = state.cycle(SENDS).setValue(POWER, 0);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            radio.join(server);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, state.getValue(SENDS) ? 0.8F : 1.2F);
        }
        Component[] colours = new Component[KNOBS];
        for (int i = 0; i < KNOBS; i++) {
            colours[i] = Component.translatable("color.minecraft." + radio.colour(i).getName());
        }
        player.displayClientMessage(Component.translatable(state.getValue(SENDS) ? "message.rttc.radio.sends" : "message.rttc.radio.receives", (Object[]) colours), true);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return !state.getValue(SENDS);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(SENDS) ? 0 : state.getValue(POWER);
    }
}
