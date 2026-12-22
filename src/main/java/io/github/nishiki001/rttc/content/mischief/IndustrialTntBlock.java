package io.github.nishiki001.rttc.content.mischief;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** For mining: a hole about 9 blocks wide. */
public class IndustrialTntBlock extends ChargeBlock {
    private static final int FUSE = 80;
    private static final float POWER = 5;

    public IndustrialTntBlock(Properties properties) {
        super(properties, FUSE);
    }

    /** As TNT, which vanilla registers in its fire block. */
    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return 100;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return 15;
    }

    @Override
    protected void explode(ServerLevel level, PrimedCharge charge) {
        Explosives.mine(charge, POWER);
    }
}
