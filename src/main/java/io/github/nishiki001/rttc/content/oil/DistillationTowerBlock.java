package io.github.nishiki001.rttc.content.oil;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Oil goes in at the back of its foot, steam at the sides, and each level has hatches of its own for what it makes. On top is a flare where the rest burns. */
public class DistillationTowerBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    static final List<MultiblockPattern> SIZES = List.of(tower(1), tower(2), tower(3), tower(4));

    public DistillationTowerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    /** Two layers for each level: windows, and over them a ring with the hatches. Nothing may stand on the last one, or a taller tower would still count as the lower one. */
    private static MultiblockPattern tower(int levels) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("XHX", "HME", "XCX");
        for (int i = 0; i < levels; i++) {
            pattern.layer("BGB", "G.G", "BGB").layer("XHX", "XMX", "XXX");
        }
        return pattern.layer("...", "...", "...").controller('C').block('M', ModBlocks.MACHINE_CASING).wall('X', ModBlocks.MACHINE_CASING, List.of(ModBlocks.FLUID_HATCH, ModBlocks.ENERGY_HATCH)).wall('E', ModBlocks.ENERGY_HATCH, List.of(ModBlocks.FLUID_HATCH, ModBlocks.MACHINE_CASING))
                .block('H', ModBlocks.FLUID_HATCH, ModBlocks.MACHINE_CASING).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).block('B', ModBlocks.STEEL_BEAM).clear('.').build();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(DistillationTowerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DistillationTowerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextInt(4) == 0) {
            level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.3F, 0.6F, false);
        }
        if (level.getBlockEntity(pos) instanceof DistillationTowerBlockEntity tower && tower.isBurning()) {
            BlockPos top = pos.relative(state.getValue(FACING).getOpposite()).above(2 * tower.levels() + 1);
            for (int i = 0; i < 4; i++) {
                double x = top.getX() + 0.3 + 0.4 * random.nextDouble(), z = top.getZ() + 0.3 + 0.4 * random.nextDouble();
                level.addParticle(i == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, x, top.getY() + 0.1, z, 0, 0.08, 0);
            }
        }
    }
}
