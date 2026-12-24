package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The wheel is 5x5 around its axle, and a monster runs in it. */
public class TreadwheelBlock extends RotorBlock {
    public TreadwheelBlock(Properties properties) {
        super(properties);
    }

    /** Sneaking lets the monster go. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() && level.getBlockEntity(pos) instanceof TreadwheelBlockEntity wheel) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (wheel.letGo()) {
                return InteractionResult.CONSUME;
            }
        }
        return KineticStatus.use(level, pos, player);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TreadwheelBlockEntity(pos, state);
    }
}
