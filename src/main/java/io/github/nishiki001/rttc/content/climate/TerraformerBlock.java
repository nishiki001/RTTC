package io.github.nishiki001.rttc.content.climate;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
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

/** A mast with a ring on top that gives the land around it another climate. */
public class TerraformerBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller to the ring. */
    private static final int TO_RING = 6;
    /** From the mast to the ring. */
    static final int RING = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("     ", " WWW ", " WSW ", " WCW ", "     ")
            .layer("     ", "     ", "  S  ", "     ", "     ")
            .layer("     ", "     ", "  S  ", "     ", "     ")
            .layer("     ", "     ", "  S  ", "     ", "     ")
            .layer("     ", "     ", "  S  ", "     ", "     ")
            .layer("  S  ", "  S  ", "SSSSS", "  S  ", "  S  ")
            .layer(" NNN ", "N   N", "N G N", "N   N", " NNN ")
            .controller('C').block('S', ModBlocks.STEEL_BEAM).block('N', ModBlocks.WINDING).block('G', ModBlocks.HARDENED_GLASS)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL))
            .build();

    public TerraformerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(TerraformerBlock::new);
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

    /** The middle of the mast, at the bottom. */
    static BlockPos mast(BlockPos controller, BlockState state) {
        return controller.relative(state.getValue(FACING).getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TerraformerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** Sparks fall out of the ring. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        BlockPos ring = mast(pos, state).above(TO_RING);
        for (int i = 0; i < 4; i++) {
            double angle = random.nextDouble() * 2 * Math.PI;
            level.addParticle(ParticleTypes.END_ROD, ring.getX() + 0.5 + RING * Math.cos(angle), ring.getY(), ring.getZ() + 0.5 + RING * Math.sin(angle), 0.08 * Math.cos(angle), -0.05, 0.08 * Math.sin(angle));
        }
    }
}
