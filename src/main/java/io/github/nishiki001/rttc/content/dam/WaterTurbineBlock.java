package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.kinetic.LargeRotorBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A bearing of a steel wheel, 9 blocks across and 3 wide, in front of a dam. Water comes through the grates at the top, runs down a flume and falls over the
 * wheel. The shaft comes out of the bearing, so the dam is on its left or on its right: those are the two "sizes".
 */
public class WaterTurbineBlock extends LargeRotorBlock {
    /** From the axle: to the edge of the wheel, to the grates, and up to them. */
    private static final int RADIUS = 4, TO_GRATES = 5;
    /** The wheel and both bearings. */
    private static final int WIDE = 5;
    private static final int LENGTH = TO_GRATES + RADIUS + 1, HEIGHT = 2 * TO_GRATES + 1;
    static final List<MultiblockPattern> SIZES = Stream.of(false, true).map(WaterTurbineBlock::wheel).toList();

    public WaterTurbineBlock(Properties properties) {
        super(properties, SIZES);
    }

    /** Round things are easier to calculate than to type. */
    private static MultiblockPattern wheel(boolean damOnTheRight) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y < HEIGHT; y++) {
            String[] rows = new String[WIDE];
            for (int across = 0; across < WIDE; across++) {
                StringBuilder symbols = new StringBuilder();
                for (int from = 0; from < LENGTH; from++) {
                    symbols.append(part(y - TO_GRATES, from - TO_GRATES, across));
                }
                rows[across] = (damOnTheRight ? symbols.reverse() : symbols).toString();
            }
            pattern.layer(rows);
        }
        return pattern.controller('C').block('M', ModBlocks.MACHINE_CASING).block('B', () -> Blocks.STONE_BRICKS).block('I', () -> Blocks.IRON_BARS).clear('.').build();
    }

    /** Up from the axle, and away from the dam. */
    private static char part(int up, int away, int across) {
        boolean side = across == 0 || across == WIDE - 1;
        if (away <= TO_GRATES - 8 && up >= RADIUS) { // the flume
            return up == RADIUS || side ? 'M' : away == -TO_GRATES ? 'I' : '.';
        }
        if (side) {
            return up == 0 && away == 0 ? across == 0 ? 'M' : 'C' : up < 0 && Math.abs(away) <= (1 - up) / 2 ? 'B' : ' ';
        }
        boolean falling = away == RADIUS && up < 0 && up > -TO_GRATES;
        return up * up + away * away <= RADIUS * (RADIUS + 1) || falling ? '.' : ' ';
    }

    /** Where the dam is, for one of the sizes. */
    public static Direction toDam(BlockState state, int size) {
        Direction facing = state.getValue(FACING);
        return size == 0 ? facing.getClockWise() : facing.getCounterClockWise();
    }

    @Override
    public BlockPos hub(BlockPos pos, BlockState state, int size) {
        return pos.relative(state.getValue(FACING).getOpposite(), WIDE / 2);
    }

    /** Where there must be water. */
    static List<BlockPos> intakes(BlockState state, BlockPos pos, int size) {
        BlockPos middle = pos.relative(state.getValue(FACING).getOpposite(), WIDE / 2).relative(toDam(state, size), TO_GRATES + 1).above(TO_GRATES);
        return List.of(middle, middle.relative(state.getValue(FACING)), middle.relative(state.getValue(FACING).getOpposite()));
    }

    /** The lowest water that counts. */
    static int bottom(BlockPos pos) {
        return pos.getY() - TO_GRATES;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterTurbineBlockEntity(pos, state);
    }
}
