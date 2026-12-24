package io.github.nishiki001.rttc.content.dam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Stands at the foot of a dam: water in through the grates at the back, out through the one below the controller, 1000 V from the terminal on the top. */
public class WaterTurbineBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MIM", "M.M", "MIM")
            .layer("MIM", "G.G", "MCM")
            .layer("MMM", "MTM", "MMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).block('T', ModBlocks.POWER_TERMINAL).block('I', () -> Blocks.IRON_BARS).clear('.')
            .build();
    private static final int BEHIND = 3; // the first water, from the controller

    public WaterTurbineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(WaterTurbineBlock::new);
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

    static BlockPos terminal(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above();
    }

    /** Where there must be water. */
    static List<BlockPos> intakes(BlockState state, BlockPos pos) {
        BlockPos upper = pos.relative(state.getValue(FACING).getOpposite(), BEHIND);
        return List.of(upper, upper.below());
    }

    /** Where it runs off, and must be able to. */
    static BlockPos outlet(BlockState state, BlockPos pos) {
        return pos.below().relative(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTurbineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((WaterTurbineBlockEntity) be).spin.tick(s.getValue(LIT)) : super.getTicker(level, state, type);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** The water shoots out below. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        BlockPos outlet = outlet(state, pos);
        for (int i = 0; i < 12; i++) {
            double aside = random.nextDouble() - 0.5, far = random.nextDouble() * 0.6;
            double x = outlet.getX() + 0.5 + facing.getStepX() * (far - 0.5) + facing.getStepZ() * aside, z = outlet.getZ() + 0.5 + facing.getStepZ() * (far - 0.5) + facing.getStepX() * aside;
            level.addParticle(i % 4 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, x, outlet.getY() + 0.2 + 0.5 * random.nextDouble(), z, facing.getStepX() * 0.25, 0.02, facing.getStepZ() * 0.25);
        }
        if (random.nextInt(3) == 0) {
            level.playLocalSound(outlet, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.8F, 0.7F, false);
        }
    }
}
