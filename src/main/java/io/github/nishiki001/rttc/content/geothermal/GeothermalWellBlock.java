package io.github.nishiki001.rttc.content.geothermal;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModParticles;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A derrick over a hole, through which it lowers pipes to a {@link HeatExchangerBlock}. Water goes in at the left, steam comes out at the right. */
public class GeothermalWellBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller to the pipe, and how high that stands. */
    static final int RADIUS = 2, HEIGHT = 9;
    private static final String[] WIDE = {"B   B", "     ", "  P  ", "     ", "B   B"};
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MMEMM", "MMMMM", "IMPMO", "MMMMM", "MMCMM")
            .layer(WIDE).layer(WIDE).layer(WIDE)
            .layer("MMMMM", "M   M", "M P M", "M   M", "MMMMM")
            .layer(WIDE).layer(WIDE).layer(WIDE)
            .layer("MMMMM", "M M M", "MMPMM", "M M M", "MMMMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('B', ModBlocks.STEEL_BEAM).block('P', ModBlocks.WELL_PIPE).block('E', ModBlocks.ENERGY_HATCH)
            .block('I', ModBlocks.FLUID_HATCH).block('O', ModBlocks.FLUID_HATCH).build();
    private static final int PLUME_INTERVAL = 3;

    public GeothermalWellBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(GeothermalWellBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    /** The lowest pipe of the derrick. */
    static BlockPos middle(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), RADIUS);
    }

    static BlockPos waterHatch(BlockState state, BlockPos pos) {
        return middle(state, pos).relative(state.getValue(FACING).getClockWise(), RADIUS);
    }

    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return middle(state, pos).relative(state.getValue(FACING).getCounterClockWise(), RADIUS);
    }

    static BlockPos energyHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2 * RADIUS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GeothermalWellBlockEntity(pos, state);
    }

    /** One sees from far away that it works. */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide) {
            return super.getTicker(level, state, type);
        }
        return !state.getValue(LIT) ? null : (l, pos, s, be) -> {
            if (l.getGameTime() % PLUME_INTERVAL == 0) {
                BlockPos top = middle(s, pos).above(HEIGHT);
                l.addAlwaysVisibleParticle(ModParticles.PLUME.get(), true, top.getX() + 0.5, top.getY() + 0.2, top.getZ() + 0.5, l.random.nextGaussian() * 0.01,
                        0.1 + l.random.nextDouble() * 0.04, l.random.nextGaussian() * 0.01);
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GeothermalWellBlockEntity well) {
            Block.popResource(level, pos, well.pipes.takeAll());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
