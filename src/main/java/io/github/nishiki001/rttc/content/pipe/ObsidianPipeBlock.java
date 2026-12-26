package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Picks up what lies around it: right next to it by itself, and from further away while an actuator drives it. */
public class ObsidianPipeBlock extends ItemPipeBlock {
    public ObsidianPipeBlock(Properties properties) {
        super(PipeMaterial.OBSIDIAN, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(ObsidianPipeBlock::new);
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.OBSIDIAN_PIPE.get();
    }

    @Override
    protected boolean reaches(Level level, BlockState nextState, BlockPos next, Direction side) {
        return ActuatorBlock.drives(nextState, side.getOpposite()) || super.reaches(level, nextState, next, side);
    }
}
