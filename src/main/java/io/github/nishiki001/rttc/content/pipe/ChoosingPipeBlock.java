package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** An extractor pipe that only takes what the player chooses. */
public class ChoosingPipeBlock extends ExtractorPipeBlock {
    public ChoosingPipeBlock(Properties properties) {
        super(PipeMaterial.CHOOSING, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(ChoosingPipeBlock::new);
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.CHOOSING_PIPE.get();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Panelled.open(level, pos, player);
    }
}
