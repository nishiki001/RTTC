package io.github.nishiki001.rttc.content.windpower;

import io.github.nishiki001.rttc.kinetic.LargeRotorBlock;
import io.github.nishiki001.rttc.kinetic.ShaftHatchOwner;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The front of the foot. On that stands a mast, one of three heights, and the blades turn in front of its top, right above this block. The shaft comes out of a hatch in the foot. */
public class WindTurbineBlock extends LargeRotorBlock implements ShaftHatchOwner {
    /** In blocks, by size. */
    private static final int[] MASTS = {12, 18, 24};
    static final List<MultiblockPattern> SIZES = Stream.of(0, 1, 2).map(size -> turbine(MASTS[size])).toList();

    public WindTurbineBlock(Properties properties) {
        super(properties, SIZES);
    }

    private static MultiblockPattern turbine(int mast) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("EEE", "EME", "ECE");
        for (int i = 0; i < mast; i++) {
            pattern.layer("   ", " W ", "   ");
        }
        return pattern.layer("   ", " M ", " . ").controller('C').block('M', ModBlocks.MACHINE_CASING).wall('E', ModBlocks.MACHINE_CASING, List.of(ModBlocks.SHAFT_HATCH))
                .block('W', () -> Blocks.WHITE_CONCRETE, () -> Blocks.LIGHT_GRAY_CONCRETE).clear('.').build();
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return ShaftHatchOwner.super.connects(state, side);
    }

    @Override
    public BlockPos hub(BlockPos pos, BlockState state, int size) {
        return pos.above(MASTS[size] + 1);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindTurbineBlockEntity(pos, state);
    }
}
