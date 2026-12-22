package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Each side has a colour, and in the screen a row of that colour for what goes there. */
public class SortingPipeBlock extends ItemPipeBlock {
    public SortingPipeBlock(Properties properties) {
        super(PipeMaterial.DIAMOND, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(SortingPipeBlock::new);
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.SORTING_PIPE.get();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SortingPipeBlockEntity pipe) {
            player.openMenu(pipe);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
