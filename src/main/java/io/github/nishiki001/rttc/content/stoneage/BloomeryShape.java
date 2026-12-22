package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The bloomery's 3x3x4 shell: three hollow rings of adobe bricks, and a top layer without corners. The controller is the
 * middle of one side in the bottom ring. It has no floor of its own, and the shaft in the middle must be clear.
 */
public final class BloomeryShape {
    public static final int HEIGHT = 4;
    /** Adobe brick blocks in a complete shell, besides the controller. */
    public static final int BRICKS = 27;

    /** {@code missing}: places without adobe bricks. {@code blocked}: things in the shaft. */
    public record Check(List<BlockPos> missing, List<BlockPos> blocked, boolean loaded) {
        public boolean complete() {
            return this.loaded && this.missing.isEmpty() && this.blocked.isEmpty();
        }
    }

    private BloomeryShape() {}

    /** Bottom block of the shaft. */
    public static BlockPos shaft(BlockPos controller, Direction facing) {
        return controller.relative(facing.getOpposite());
    }

    public static Check check(Level level, BlockPos controller, Direction facing) {
        List<BlockPos> missing = new ArrayList<>();
        List<BlockPos> blocked = new ArrayList<>();
        BlockPos shaft = shaft(controller, facing);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    BlockPos pos = shaft.offset(x, y, z);
                    boolean corner = x != 0 && z != 0;
                    if (pos.equals(controller) || (corner && y == HEIGHT - 1)) {
                        continue;
                    }
                    if (!level.isLoaded(pos)) {
                        return new Check(List.of(), List.of(), false);
                    }
                    BlockState state = level.getBlockState(pos);
                    if (x == 0 && z == 0) {
                        if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) { // snow and grass don't matter
                            blocked.add(pos);
                        }
                    } else if (!state.is(ModBlocks.ADOBE_BRICKS)) {
                        missing.add(pos);
                    }
                }
            }
        }
        return new Check(missing, blocked, true);
    }
}
