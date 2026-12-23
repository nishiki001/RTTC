package io.github.nishiki001.rttc.content.factory;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Coloured fog while it has a redstone signal. The server only knows whether it is on; each client makes its own fog. */
public class SmokeMachineBlock extends DyedMachineBlock {
    private static final int PUFF = 14;
    private static final float BIG = 4;

    public SmokeMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(SmokeMachineBlock::new);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            DustParticleOptions fog = new DustParticleOptions(Vec3.fromRGB24(state.getValue(COLOUR).getTextureDiffuseColor()).toVector3f(), BIG);
            for (int i = 0; i < PUFF; i++) {
                level.addParticle(fog, pos.getX() + 0.5 + random.nextGaussian() * 0.9, pos.getY() + 1.1 + random.nextDouble() * 1.2, pos.getZ() + 0.5 + random.nextGaussian() * 0.9, 0, 0, 0);
            }
        }
    }
}
