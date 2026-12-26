package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The controller of a big boiler: water goes in at the back, steam comes out of the top. */
public class LargeBoilerBlock extends BoilerBlock implements MultiblockController {
    public static final MapCodec<LargeBoilerBlock> CODEC = simpleCodec(LargeBoilerBlock::new);
    /** What its walls are made of, once it has seen them. Only for the looks. */
    public static final BooleanProperty STEEL = BooleanProperty.create("steel");
    static final List<MultiblockPattern> SIZES = Stream.of(BoilerTier.values()).map(tier -> tier.pattern).toList();

    public LargeBoilerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STEEL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STEEL);
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeBoilerBlockEntity(pos, state);
    }

    /** The hatch in the middle of the top layer. */
    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above(3);
    }

    static BlockPos waterHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    protected BlockPos vent(BlockState state, BlockPos pos) {
        return steamHatch(state, pos).above();
    }
}
