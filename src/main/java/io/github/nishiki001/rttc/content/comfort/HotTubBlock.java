package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Warm water to sit in. All that touch are one tub, and a fire below one of them warms them all. Nothing happens while nobody sits in it. */
public class HotTubBlock extends Block implements Seat {
    /** The sides where it goes on, without a wall. */
    private static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    /** In blocks. What is larger stays cold and dry at its far end. */
    static final int LARGEST = 36;
    /** Ticks from one look at the fire and the company to the next. */
    static final int LOOKS = 40;
    /** After so many ticks in it the warmth stays for a while when one gets out. Both numbers are 20 above a multiple of 50, the ticks at which the effect heals, so that none is skipped. */
    static final int SOAK = 400;
    private static final int SHORT = 120, LONG = 620;
    private static final VoxelShape FLOOR = box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape[] WALLS = {box(0, 0, 14, 16, 14, 16), box(0, 0, 0, 2, 14, 16), box(0, 0, 0, 16, 14, 2), box(14, 0, 0, 16, 14, 16)}; // as Direction counts them: south, west, north, east

    private final Map<BlockState, VoxelShape> shapes;

    public HotTubBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState().setValue(FILLED, false);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(SIDES.get(side), false);
        }
        registerDefaultState(state);
        this.shapes = getShapeForEachState(HotTubBlock::shape);
    }

    @Override
    protected MapCodec<HotTubBlock> codec() {
        return simpleCodec(HotTubBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
        Direction.Plane.HORIZONTAL.forEach(side -> builder.add(SIDES.get(side)));
    }

    private static VoxelShape shape(BlockState state) {
        VoxelShape shape = FLOOR;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!state.getValue(SIDES.get(side))) {
                shape = Shapes.or(shape, WALLS[side.get2DDataValue()]);
            }
        }
        return shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState next = context.getLevel().getBlockState(context.getClickedPos().relative(side));
            if (next.is(this)) {
                state = state.setValue(SIDES.get(side), true).setValue(FILLED, state.getValue(FILLED) || next.getValue(FILLED));
            }
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side.getAxis().isHorizontal() ? state.setValue(SIDES.get(side), neighbour.is(this)) : state;
    }

    /** All blocks of the tub, this one first. */
    private Set<BlockPos> tub(Level level, BlockPos pos) {
        Set<BlockPos> tub = new LinkedHashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>(List.of(pos));
        while (!open.isEmpty() && tub.size() < LARGEST) {
            BlockPos at = open.poll();
            if (tub.add(at)) {
                Direction.Plane.HORIZONTAL.stream().map(at::relative).filter(next -> !tub.contains(next) && level.isLoaded(next) && level.getBlockState(next).is(this)).forEach(open::add);
            }
        }
        return tub;
    }

    private static boolean warms(BlockState below) {
        return below.is(ModTags.WARMS_HOT_TUBS) && below.getOptionalValue(BlockStateProperties.LIT).orElse(true);
    }

    boolean isWarm(Level level, BlockPos pos) {
        return level.getBlockState(pos).getValue(FILLED) && tub(level, pos).stream().anyMatch(at -> warms(level.getBlockState(at.below())));
    }

    /** One bucket fills all of it, or this would be work. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET) || state.getValue(FILLED)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            for (BlockPos at : tub(level, pos)) {
                level.setBlock(at, level.getBlockState(at).setValue(FILLED, true), UPDATE_CLIENTS);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1, 1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionResult result = Seat.sit(state, level, pos, player);
        if (!level.isClientSide && result.consumesAction() && !isWarm(level, pos)) {
            player.displayClientMessage(Component.translatable(state.getValue(FILLED) ? "message.rttc.hot_tub.cold" : "message.rttc.hot_tub.empty"), true);
        }
        return result;
    }

    @Nullable
    @Override
    public Direction front(BlockState state) {
        return null;
    }

    @Override
    public double height() {
        return 0.2;
    }

    /** Warm water heals slowly, in company twice as fast, and for a while longer after a good soak. */
    @Override
    public void sits(ServerLevel level, BlockPos pos, LivingEntity sitter, int ticks) {
        if (ticks % LOOKS == 0 && isWarm(level, pos)) {
            Set<BlockPos> tub = tub(level, pos);
            boolean company = level.players().stream().anyMatch(other -> other != sitter && other.getVehicle() instanceof SofaSeat seat && tub.contains(seat.blockPosition()));
            sitter.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks < SOAK ? SHORT : LONG, company ? 1 : 0, true, false, true));
            if (sitter.getHealth() < sitter.getMaxHealth()) {
                level.sendParticles(ParticleTypes.HEART, sitter.getX(), sitter.getEyeY() + 0.4, sitter.getZ(), 1, 0.2, 0.1, 0.2, 0);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FILLED) && random.nextInt(3) == 0 && isWarm(level, pos)) {
            double x = pos.getX() + random.nextDouble(), z = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 0.9, z, 0, 0.02, 0);
            level.addParticle(ParticleTypes.BUBBLE_POP, z - pos.getZ() + pos.getX(), pos.getY() + 0.8, x - pos.getX() + pos.getZ(), 0, 0.01, 0);
            if (random.nextInt(8) == 0) {
                level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.3F, 1, false);
            }
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(SIDES.get(rotation.rotate(side)), state.getValue(SIDES.get(side)));
        }
        return turned;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(SIDES.get(mirror.mirror(side)), state.getValue(SIDES.get(side)));
        }
        return turned;
    }
}
