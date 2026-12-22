package io.github.nishiki001.rttc.content.workbench;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Crafts what lies in its grid, on a shaft. The result comes out of the front. */
public class WorkbenchBlock extends GathererBlock {
    public WorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkbenchBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WorkbenchBlockEntity workbench) {
            player.openMenu(workbench);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
