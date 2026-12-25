package io.github.nishiki001.rttc.content.mischief;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

/** Works like TNT, but goes off in its own way. */
public abstract class ChargeBlock extends TntBlock {
    private final int fuse;

    protected ChargeBlock(Properties properties, int fuse) {
        super(properties);
        this.fuse = fuse;
    }

    /** On the server, when the time is up. */
    protected abstract void explode(ServerLevel level, PrimedCharge charge);

    /** On the server, every tick until then. */
    protected void countDown(ServerLevel level, PrimedCharge charge) {}

    /** With shears. */
    protected boolean canBeDisarmed(PrimedCharge charge) {
        return true;
    }

    /** How long it burns when another explosion lights it. */
    protected int shortFuse(Level level) {
        return level.random.nextInt(this.fuse / 4) + this.fuse / 8;
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction side, @Nullable LivingEntity igniter) {
        light(level, pos, igniter, this.fuse);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        light(level, pos, explosion.getIndirectSourceEntity(), shortFuse(level));
    }

    /** With its whole fuse. */
    PrimedCharge charge(Level level, BlockPos pos, @Nullable LivingEntity igniter) {
        return new PrimedCharge(level, pos, defaultBlockState(), igniter, this.fuse);
    }

    void light(Level level, BlockPos pos, @Nullable LivingEntity igniter, int fuse) {
        if (!level.isClientSide) {
            level.addFreshEntity(new PrimedCharge(level, pos, defaultBlockState(), igniter, fuse));
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
            level.gameEvent(igniter, GameEvent.PRIME_FUSE, pos);
        }
    }
}
