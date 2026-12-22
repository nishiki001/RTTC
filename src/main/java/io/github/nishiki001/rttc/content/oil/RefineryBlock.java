package io.github.nishiki001.rttc.content.oil;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Oil in at the back, diesel out on the left and tar on the right, as seen from the front; both can be seen in its windows. */
public class RefineryBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int HEIGHT = 4;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MHM", "HMH", " C ")
            .layer("GMG", "GMG", "   ")
            .layer("GMG", "GMG", "   ")
            .layer("MMM", "MMM", "   ")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('G', () -> Blocks.GLASS).block('H', ModBlocks.FLUID_HATCH)
            .build();

    public RefineryBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(RefineryBlock::new);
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

    static BlockPos oilHatch(BlockPos pos, Direction facing) {
        return pos.relative(facing.getOpposite(), 2);
    }

    static BlockPos dieselHatch(BlockPos pos, Direction facing) {
        return pos.relative(facing.getOpposite()).relative(facing.getClockWise());
    }

    static BlockPos tarHatch(BlockPos pos, Direction facing) {
        return pos.relative(facing.getOpposite()).relative(facing.getCounterClockWise());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RefineryBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))
                && level.getBlockEntity(pos) instanceof RefineryBlockEntity refinery) {
            player.displayClientMessage(refinery.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextInt(4) == 0) {
            level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.3F, 0.6F, false);
        }
        if (level.getBlockEntity(pos) instanceof RefineryBlockEntity refinery && refinery.isBurningTar()) {
            BlockPos top = pos.relative(state.getValue(FACING).getOpposite()).above(HEIGHT);
            for (int i = 0; i < 4; i++) {
                double x = top.getX() + 0.3 + 0.4 * random.nextDouble(), z = top.getZ() + 0.3 + 0.4 * random.nextDouble();
                level.addParticle(i == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, x, top.getY() + 0.1, z, 0, 0.08, 0);
            }
        }
    }
}
