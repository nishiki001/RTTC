package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Takes items out of the inventories it touches while an actuator at its side drives it, and hands them to the other pipes. */
public class ExtractorPipeBlock extends ItemPipeBlock {
    public ExtractorPipeBlock(Properties properties) {
        this(PipeMaterial.WOOD, properties);
    }

    protected ExtractorPipeBlock(PipeMaterial material, Properties properties) {
        super(material, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(ExtractorPipeBlock::new);
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return ModBlockEntities.EXTRACTOR_PIPE.get();
    }

    @Override
    protected boolean reaches(Level level, BlockState nextState, BlockPos next, Direction side) {
        return ActuatorBlock.drives(nextState, side.getOpposite()) || super.reaches(level, nextState, next, side);
    }
}
