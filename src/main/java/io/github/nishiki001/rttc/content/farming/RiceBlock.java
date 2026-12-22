package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/** The lower half of rice: stands in water like seagrass, on farmland. Grown up it carries {@link RiceEarsBlock}, again and again. */
public class RiceBlock extends BushBlock implements BonemealableBlock, LiquidBlockContainer {
    public static final MapCodec<RiceBlock> CODEC = simpleCodec(RiceBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int MAX_AGE = 3;
    /** Of its random ticks, one in this many makes it grow. */
    static final int SLOWNESS = 5;

    public RiceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    /** Hoes don't work under water; for rice they do, where it is one block deep. */
    public static void onToolUse(BlockEvent.BlockToolModificationEvent event) {
        BlockState state = event.getState();
        if (event.getItemAbility() == ItemAbilities.HOE_TILL && (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH))
                && event.getLevel().getBlockState(event.getPos().above()).is(Blocks.WATER)
                && event.getLevel().getFluidState(event.getPos().above()).isSource() && event.getLevel().isEmptyBlock(event.getPos().above(2))) {
            event.setFinalState(Blocks.FARMLAND.defaultBlockState());
        }
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof FarmBlock;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel().getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource() && context.getLevel().isEmptyBlock(pos.above()) ? super.getStateForPlacement(context) : null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        BlockState now = super.updateShape(state, side, neighbour, level, pos, neighbourPos);
        if (!now.isAir()) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return now;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return Fluids.WATER.getSource(false);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return false;
    }

    /** Whether there is something left to grow: itself, or new ears. */
    private static boolean canGrow(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < MAX_AGE || level.isEmptyBlock(pos.above());
    }

    private static void grow(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(AGE) < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
        } else {
            level.setBlock(pos.above(), ModBlocks.RICE_EARS.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (canGrow(level, pos, state) && level.getRawBrightness(pos.above(), 0) >= 9
                && CommonHooks.canCropGrow(level, pos, state, random.nextInt(SLOWNESS) == 0)) {
            grow(level, pos, state);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        BlockState above = level.getBlockState(pos.above());
        return canGrow(level, pos, state) || above.getBlock() instanceof RiceEarsBlock ears && !ears.isMaxAge(above);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (canGrow(level, pos, state)) {
            grow(level, pos, state);
        } else if (level.getBlockState(pos.above()).getBlock() instanceof CropBlock ears) {
            ears.growCrops(level, pos.above(), level.getBlockState(pos.above()));
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.RICE.get());
    }
}
