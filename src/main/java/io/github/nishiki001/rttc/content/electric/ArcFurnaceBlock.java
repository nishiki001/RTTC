package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** An open bowl of fire bricks with three electrodes of coal above it: the {@link ElectricFurnaceBlockEntity electric furnace} for a whole factory. */
public class ArcFurnaceBlock extends TerminalMachineBlock {
    /** From the controller back to the middle, and from there to the outermost blocks of the bath. */
    public static final int TO_MIDDLE = 3, BATH = 2;
    /** How high the melt stands above the bottom of the controller. */
    public static final double SURFACE = 1.7;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MWWWWWM", "WFFFFFW", "WFFFFFW", "WFFFFFW", "WFFFFFW", "WFFFFFW", "MWWCWWM")
            .layer("MFGGGFM", "F.....F", "G.....G", "G.....G", "G.....G", "F.....F", "MFGGGFM")
            .layer("M     M", " ..... ", " ..... ", " ..... ", " ..... ", " ..... ", "M     M")
            .layer("M     M", " ..... ", " .K.K. ", " ..... ", " ..K.. ", " ..... ", "M     M")
            .layer("M     M", " ..... ", " .K.K. ", " ..... ", " ..K.. ", " ..... ", "M     M")
            .layer("MMMMMMM", "M     M", "MMSMSMM", "M     M", "MMMSMMM", "M     M", "MMMMMMM")
            .layer("       ", "       ", "  N N  ", "       ", "   N   ", "       ", "       ")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('F', ModBlocks.FIRE_BRICKS).block('K', () -> Blocks.COAL_BLOCK).block('S', ModBlocks.STEEL_BLOCK)
            .block('N', ModBlocks.WINDING).wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public ArcFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ArcFurnaceBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcFurnaceBlockEntity(pos, state);
    }

    /** Sparks and smoke out of the bowl. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Vec3 middle = Vec3.atBottomCenterOf(pos.relative(state.getValue(FACING).getOpposite(), TO_MIDDLE)).add(0, SURFACE, 0);
        for (int i = 0; i < 4; i++) {
            double x = middle.x + (random.nextDouble() * 2 - 1) * BATH, z = middle.z + (random.nextDouble() * 2 - 1) * BATH;
            level.addParticle(i == 0 ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE, true, x, middle.y + 0.1, z, 0, i == 0 ? 0 : 0.08, 0);
        }
    }
}
