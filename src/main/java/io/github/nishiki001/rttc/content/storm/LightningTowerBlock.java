package io.github.nishiki001.rttc.content.storm;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** At the foot of a tower of steel beams, in the middle of the front row of its coils. */
public class LightningTowerBlock extends FacingElectricBlock implements MultiblockController {
    /** How the legs bend: 1 would be a pyramid. */
    private static final double BEND = 1.4;
    static final List<MultiblockPattern> SIZES = List.of(tower(2, 8, 3, 1, 4), tower(4, 16, 4, 2, 5, 10), tower(6, 26, 6, 3, 7, 14));

    public LightningTowerBlock(Properties properties) {
        super(properties);
    }

    /**
     * half is how far its feet are from the middle, body how high the platform under its mast is, and platforms are those below that one. Calculated, because the
     * three have 66 layers together.
     */
    private static MultiblockPattern tower(int half, int body, int mast, int coils, int... platforms) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        int before = half;
        for (int y = 0; y <= body + mast; y++) {
            char[][] layer = new char[2 * half + 1][2 * half + 1];
            for (char[] row : layer) {
                Arrays.fill(row, ' ');
            }
            int height = y, wide = Math.max(1, (int) Math.round(half * Math.pow(Math.max(0, 1 - (double) y / body), BEND)));
            for (int row = -half; row <= half; row++) {
                for (int column = -half; column <= half; column++) {
                    int far = Math.max(Math.abs(row), Math.abs(column)), near = Math.min(Math.abs(row), Math.abs(column));
                    boolean leg = near == wide && far == wide || wide < before && far == before && near >= wide; // where it bends, the parts of a leg still touch
                    boolean platform = y == body ? far <= 1 : far == wide && Arrays.stream(platforms).anyMatch(p -> p == height);
                    if (y > body ? far == 0 : leg || platform) {
                        layer[half + row][half + column] = y == body + mast ? 'L' : 'B';
                    } else if (y < coils && far <= 1) {
                        layer[half + row][half + column] = y == 0 && row == 1 && column == 0 ? 'C' : 'W';
                    }
                }
            }
            before = wide;
            pattern.layer(Arrays.stream(layer).map(String::new).toArray(String[]::new));
        }
        return pattern.controller('C').block('B', ModBlocks.STEEL_BEAM).block('L', () -> Blocks.LIGHTNING_ROD)
                .wall('W', ModBlocks.WINDING, List.of(ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING)).build();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LightningTowerBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightningTowerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
