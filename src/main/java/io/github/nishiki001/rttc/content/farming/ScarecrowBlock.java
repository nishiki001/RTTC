package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.machine.TwoHigh;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRegistries;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Around it nobody tramples a field, and no rabbit eats from it. The game finds it as it finds a villager's workplace, so it does nothing by itself. The colour is that of its shirt. */
public class ScarecrowBlock extends DyedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** In blocks. */
    static final int RANGE = 16;
    public static final DeferredHolder<PoiType, PoiType> PLACE = ModRegistries.POI_TYPES.register("scarecrow", () -> new PoiType(states(), 0, 1));
    private static final VoxelShape LOWER = box(4, 0, 4, 12, 16, 12), UPPER = box(4, 0, 4, 12, 15, 12);

    public ScarecrowBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TwoHigh.HALF, DoubleBlockHalf.LOWER));
    }

    private static Set<BlockState> states() {
        return ModBlocks.SCARECROW.get().getStateDefinition().getPossibleStates().stream().filter(state -> !TwoHigh.isUpper(state)).collect(Collectors.toUnmodifiableSet());
    }

    private static boolean isNear(ServerLevel level, BlockPos pos) {
        return level.getPoiManager().getInRange(type -> type.is(PLACE.getKey()), pos, RANGE, PoiManager.Occupancy.ANY).findAny().isPresent();
    }

    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel() instanceof ServerLevel level && isNear(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    /** Rabbits ask this only before they look for a field. */
    public static void onGrief(EntityMobGriefingEvent event) {
        if (event.getEntity() instanceof Rabbit rabbit && rabbit.level() instanceof ServerLevel level && isNear(level, rabbit.blockPosition())) {
            event.setCanGrief(false);
        }
    }

    @Override
    protected MapCodec<ScarecrowBlock> codec() {
        return simpleCodec(ScarecrowBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, TwoHigh.HALF);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return TwoHigh.fits(context) ? defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        TwoHigh.placeUpper(level, pos, state);
    }

    /** The lower half has the shirt, wherever one clicks. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos lower = TwoHigh.isUpper(state) ? pos.below() : pos;
        BlockState shirt = level.getBlockState(lower);
        return shirt.is(this) ? dye(stack, shirt, level, lower, player, hit) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return TwoHigh.together(state, side, neighbour);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        TwoHigh.breakLower(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TwoHigh.isUpper(state) ? UPPER : LOWER;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
