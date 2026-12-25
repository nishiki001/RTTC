package io.github.nishiki001.rttc.content.mischief;

import net.minecraft.server.level.ServerLevel;

/** Industrial TNT for under water and lava. Neither lava nor fire next to it lights it. */
public class SealedChargeBlock extends ChargeBlock {
    private static final int FUSE = 80;

    public SealedChargeBlock(Properties properties) {
        super(properties, FUSE);
    }

    @Override
    protected void explode(ServerLevel level, PrimedCharge charge) {
        Explosives.mineSubmerged(charge, IndustrialTntBlock.POWER);
    }
}
