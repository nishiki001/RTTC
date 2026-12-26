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
 * wheel. Seen from the front, the dam is behind the bearing, the wheel at one side of it and the shaft at the other: those are the two "sizes".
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
    private static MultiblockPattern wheel(boolean onTheLeft) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y < HEIGHT; y++) {
            String[] rows = new String[LENGTH];
            for (int from = 0; from < LENGTH; from++) {
                StringBuilder symbols = new StringBuilder();
                for (int across = 0; across < WIDE; across++) {
                    symbols.append(part(y - TO_GRATES, from - TO_GRATES, across));
                }
                rows[from] = (onTheLeft ? symbols : symbols.reverse()).toString();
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

    public static Direction toDam(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    /** Where the shaft comes out, for one of the sizes. */
    public static Direction toShaft(BlockState state, int size) {
        Direction facing = state.getValue(FACING);
        return size == 0 ? facing.getClockWise() : facing.getCounterClockWise();
    }

    /** At either end of the axle; one of them is always at the wheel. */
    @Override
    public boolean connects(BlockState state, Direction side) {
        return side.getAxis() == state.getValue(FACING).getClockWise().getAxis();
    }

    @Override
    public BlockPos hub(BlockPos pos, BlockState state, int size) {
        return pos.relative(toShaft(state, size).getOpposite(), WIDE / 2);
    }

    /** Where there must be water. */
    static List<BlockPos> intakes(BlockState state, BlockPos pos, int size) {
        Direction shaft = toShaft(state, size);
        BlockPos middle = pos.relative(shaft.getOpposite(), WIDE / 2).relative(toDam(state), TO_GRATES + 1).above(TO_GRATES);
        return List.of(middle, middle.relative(shaft), middle.relative(shaft.getOpposite()));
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
