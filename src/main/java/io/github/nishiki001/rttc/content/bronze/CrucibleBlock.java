package io.github.nishiki001.rttc.content.bronze;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The crucible's controller: melts metals together, once bellows have made it hot enough. */
public class CrucibleBlock extends HearthBlock {
    public static final MapCodec<CrucibleBlock> CODEC = simpleCodec(CrucibleBlock::new);
    /** Hot enough to work. The model then shows molten metal in the lining, which is next to this block. */
    public static final BooleanProperty HOT = BooleanProperty.create("hot");

    /** Wide and low: a solid base, and walls around an iron lining that is open at the top. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWW", "WAW", "WCW")
            .layer("AAA", "ALA", "AAA")
            .layer("   ", " . ", "   ")
            .controller('C').block('A', ModBlocks.ADOBE_BRICKS).block('W', ModBlocks.ADOBE_BRICKS, ModBlocks.AIR_HATCH)
            .block('L', ModBlocks.CRUCIBLE_LINING).clear('.')
            .build();

    public CrucibleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HOT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HOT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrucibleBlockEntity(pos, state);
    }

    @Override
    protected void animateTop(BlockState state, Level level, BlockPos lining, RandomSource random) {
        double x = lining.getX() + 0.25 + random.nextDouble() * 0.5, z = lining.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(ParticleTypes.SMOKE, x, lining.getY() + 0.9, z, 0, 0.03, 0);
        if (state.getValue(HOT) && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.LAVA, x, lining.getY() + 0.8, z, 0, 0, 0);
        }
    }
}
