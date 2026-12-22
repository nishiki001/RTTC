package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;

/** The upper half of rice, above the water: this is what you harvest. The {@link RiceBlock} below stays and grows new ones. */
public class RiceEarsBlock extends CropBlock {
    public static final MapCodec<RiceEarsBlock> CODEC = simpleCodec(RiceEarsBlock::new);
    private static final VoxelShape[] SHAPES = {box(2, 0, 2, 14, 5, 14), box(2, 0, 2, 14, 9, 14), box(2, 0, 2, 14, 13, 14), box(2, 0, 2, 14, 15, 14)};

    public RiceEarsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return RiceBlock.AGE;
    }

    @Override
    public int getMaxAge() {
        return RiceBlock.MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RiceBlock.AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[getAge(state)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof RiceBlock && state.getValue(RiceBlock.AGE) == RiceBlock.MAX_AGE;
    }

    /** Vanilla's speed depends on the farmland right below, which is water and rice here. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && CommonHooks.canCropGrow(level, pos, state, random.nextInt(RiceBlock.SLOWNESS) == 0)) {
            level.setBlock(pos, getStateForAge(getAge(state) + 1), Block.UPDATE_CLIENTS);
            CommonHooks.fireCropGrowPost(level, pos, state);
        }
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return 1;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.RICE;
    }
}
