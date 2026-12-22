package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/** Gives everybody 20 seconds to run, or to find shears. */
public class NukeBlock extends ChargeBlock {
    private static final int FUSE = 400;
    private static final int LAST = 100, BEEP = 20, FAST_BEEP = 5;

    public NukeBlock(Properties properties) {
        super(properties, FUSE);
    }

    @Override
    protected int shortFuse(Level level) {
        return FUSE;
    }

    @Override
    protected void countDown(ServerLevel level, PrimedCharge charge) {
        if (charge.getFuse() % (charge.getFuse() > LAST ? BEEP : FAST_BEEP) == 0) {
            level.playSound(null, charge.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 4, charge.getFuse() > LAST ? 1 : 1.6F);
        }
    }

    @Override
    protected void explode(ServerLevel level, PrimedCharge charge) {
        NukeBlast blast = ModEntities.NUKE_BLAST.get().create(level);
        blast.setPos(charge.position().add(0, 0.5, 0));
        blast.setOwner(charge.getOwner());
        level.addFreshEntity(blast);
    }
}
