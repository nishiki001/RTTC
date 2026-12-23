package io.github.nishiki001.rttc.content.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.HitResult;

/** Made of two kinds of planks at the {@link WoodworkingBenchBlock}: parquet and furniture. Both kinds are in the block state, so it needs no block entity. */
public class TwoWoodsBlock extends Block {
    public static final EnumProperty<Wood> FIRST = EnumProperty.create("first", Wood.class), SECOND = EnumProperty.create("second", Wood.class);

    /** How many planks of each kind it takes, and how many blocks that makes. */
    public final int planks, makes;

    public TwoWoodsBlock(Properties properties, int planks, int makes) {
        super(properties);
        this.planks = planks;
        this.makes = makes;
        registerDefaultState(defaultBlockState().setValue(FIRST, Wood.OAK).setValue(SECOND, Wood.SPRUCE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FIRST, SECOND);
    }

    public ItemStack stack(Wood first, Wood second, int count) {
        ItemStack stack = new ItemStack(this, count);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(FIRST, first).with(SECOND, second));
        return stack;
    }

    /** What such an item becomes when it is placed. */
    public BlockState stateOf(ItemStack stack) {
        return stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).apply(defaultBlockState());
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return stack(state.getValue(FIRST), state.getValue(SECOND), 1);
    }

    /** As much as the kind that burns less. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return Math.min(planks(state, FIRST).getFlammability(level, pos, side), planks(state, SECOND).getFlammability(level, pos, side));
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return Math.min(planks(state, FIRST).getFireSpreadSpeed(level, pos, side), planks(state, SECOND).getFireSpreadSpeed(level, pos, side));
    }

    private static BlockState planks(BlockState state, EnumProperty<Wood> which) {
        return state.getValue(which).planks().defaultBlockState();
    }
}
