package io.github.nishiki001.rttc.content.mischief;

import net.minecraft.server.level.ServerLevel;

/** For mining: a hole about 9 blocks wide. */
public class IndustrialTntBlock extends ChargeBlock {
    private static final int FUSE = 80;
    private static final float POWER = 5;

    public IndustrialTntBlock(Properties properties) {
        super(properties, FUSE);
    }

    @Override
    protected void explode(ServerLevel level, PrimedCharge charge) {
        Explosives.mine(charge, POWER);
    }
}
