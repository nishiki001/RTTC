package io.github.nishiki001.rttc.content.salt;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A shallow pan between mirrors, in which the sun or a fire makes brine of water. Water goes in at the back, brine comes out at the sides. */
public class EvaporatorBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Whether one sees water in the pan. */
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    /** From the controller to the middle. */
    static final int RADIUS = 2;
    private static final String FULL = "MMMMM", RIM = "M...M";
    /** So many rims of mirrors fit on top of each other. */
    static final int MOST = 5;
    static final List<MultiblockPattern> SIZES = IntStream.rangeClosed(1, MOST).mapToObj(EvaporatorBlock::pan).toList();

    public EvaporatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(FILLED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(EvaporatorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT, FILLED);
    }

    private static MultiblockPattern pan(int rims) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("WWIWW", "WWWWW", "OWWWO", "WWWWW", "WWCWW");
        for (int i = 0; i < rims; i++) {
            pattern.layer(FULL, RIM, RIM, RIM, FULL);
        }
        return pattern.controller('C').block('W', ModBlocks.ADOBE_BRICKS).block('I', ModBlocks.FLUID_HATCH).block('O', ModBlocks.FLUID_HATCH, ModBlocks.ADOBE_BRICKS).block('M', ModBlocks.MIRROR).clear('.')
                .build();
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    /** Of the pan's floor. */
    static BlockPos middle(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), RADIUS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EvaporatorBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            BlockPos middle = middle(state, pos);
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.CLOUD, middle.getX() - 1 + 3 * random.nextDouble(), middle.getY() + 1.8, middle.getZ() - 1 + 3 * random.nextDouble(), 0, 0.03, 0);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
