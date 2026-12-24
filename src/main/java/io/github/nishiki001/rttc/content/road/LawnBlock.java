package io.github.nishiki001.rttc.content.road;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

/** Short grass, light or dark, depending on which way somebody mowed it. It stays short until it gets bone meal. */
public class LawnBlock extends Block implements BonemealableBlock {
    public static final BooleanProperty DARK = BooleanProperty.create("dark");

    public LawnBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(DARK, false));
    }

    /** So there and back makes stripes. */
    public static boolean isDark(Direction way) {
        return way.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(LawnBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DARK);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(DARK, isDark(context.getHorizontalDirection()));
    }

    /** Farmland and paths, as grass does. */
    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        return Blocks.GRASS_BLOCK.defaultBlockState().getToolModifiedState(context, ability, simulate);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
    }
}
