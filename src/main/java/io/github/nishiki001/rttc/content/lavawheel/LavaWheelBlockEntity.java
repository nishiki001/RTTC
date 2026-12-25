package io.github.nishiki001.rttc.content.lavawheel;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.LargeRotorBlockEntity;
import io.github.nishiki001.rttc.kinetic.SpokedWheelBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** The lava sea turns it. Only in the Nether is lava thin enough for that: there it runs as fast as water does elsewhere. */
public class LavaWheelBlockEntity extends LargeRotorBlockEntity {
    /** In Nm. */
    public static final int POWER = 8000;
    /** Blocks of still lava that it needs, out of 220 around its lower part. */
    static final int LAVA = 160;
    private static final int SPEED = 2, LOOK_INTERVAL = 200, BUBBLE_INTERVAL = 30;
    /** That place reaches so far to both sides of the wheel's middle, along the axle, and from here down. */
    private static final int ALONG = 2, SURFACE = -2;

    private enum Problem { NONE, COLD, NO_LAVA, BLOCKED }

    private Problem problem = Problem.NONE;
    private int lava;

    public LavaWheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_WHEEL.get(), pos, state, SPEED, LOOK_INTERVAL, 1.5F);
    }

    @Override
    protected int look(ServerLevel level) {
        if (!level.dimensionType().ultraWarm()) {
            this.problem = Problem.COLD;
            return 0;
        }
        Direction along = facing(), across = along.getClockWise();
        int lava = 0;
        boolean blocked = false;
        for (int a = -ALONG; a <= ALONG; a++) {
            for (int c = -SpokedWheelBlock.RADIUS; c <= SpokedWheelBlock.RADIUS; c++) {
                BlockPos column = hub().relative(along, a).relative(across, c);
                LevelChunk chunk = KineticNetworks.loadedChunk(level, column);
                if (chunk == null) {
                    return -1;
                }
                for (int up = -SpokedWheelBlock.RADIUS; up <= SURFACE; up++) {
                    BlockPos pos = column.above(up);
                    BlockState state = chunk.getBlockState(pos);
                    lava += state.getFluidState().is(FluidTags.LAVA) && state.getFluidState().isSource() ? 1 : 0;
                    blocked |= Math.abs(a) < ALONG && SpokedWheelBlock.isWheel(up, c) && !state.getCollisionShape(level, pos).isEmpty();
                }
            }
        }
        this.lava = lava;
        this.problem = blocked ? Problem.BLOCKED : lava < LAVA ? Problem.NO_LAVA : Problem.NONE;
        return this.problem == Problem.NONE ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        String key = "message.rttc.lava_wheel.";
        return !isWhole() ? null : switch (this.problem) {
            case NONE -> null;
            case COLD -> Component.translatable(key + "cold");
            case NO_LAVA -> Component.translatable(key + "no_lava", this.lava, LAVA);
            case BLOCKED -> Component.translatable(key + "blocked");
        };
    }

    /** Glowing drops where the paddles come up again. */
    @Override
    protected void turning() {
        RandomSource random = this.level.random;
        BlockPos hub = hub();
        Direction up = facing().getClockWise(), along = facing();
        double aside = 3 * (random.nextDouble() - 0.5), x = hub.getX() + 0.5 + up.getStepX() * 5.2 + along.getStepX() * aside, z = hub.getZ() + 0.5 + up.getStepZ() * 5.2 + along.getStepZ() * aside;
        this.level.addParticle(ParticleTypes.FALLING_LAVA, x, hub.getY() + 2 * random.nextDouble() - 0.5, z, 0, 0, 0);
        if (random.nextInt(4) == 0) {
            this.level.addParticle(ParticleTypes.LAVA, x, hub.getY() - 0.9, z, 0, 0, 0);
        }
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), BUBBLE_INTERVAL) == 0) {
            this.level.playLocalSound(hub.below(3), SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 1.2F, 0.5F + 0.2F * random.nextFloat(), false);
        }
    }
}
