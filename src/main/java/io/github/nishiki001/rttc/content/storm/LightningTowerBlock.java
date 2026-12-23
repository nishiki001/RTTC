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
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** On the ground right under the tip of a copper tower. Its coils are over it, and around the rod that leads down from the tip. */
public class LightningTowerBlock extends FacingElectricBlock implements MultiblockController {
    static final List<MultiblockPattern> SIZES = List.of(tower(3, 9, 3, 1, 3), tower(5, 17, 4, 2, 4, 9), tower(8, 28, 6, 3, 6, 13));

    public LightningTowerBlock(Properties properties) {
        super(properties);
    }

    /**
     * half is how far its feet are from the middle, body how high the platform under its mast is, and platforms are those below that one; the first stands on
     * arches. Calculated, because the three have 70 layers together.
     */
    private static MultiblockPattern tower(int half, int body, int mast, int coils, int... platforms) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        int before = half;
        for (int y = 0; y <= body + mast; y++) {
            int height = y, wide = y > body ? 0 : Math.max(1, (int) Math.round(half * Math.pow(1 - (double) y / body, 2)));
            boolean platform = y == body || Arrays.stream(platforms).anyMatch(p -> p == height);
            char[][] layer = new char[2 * half + 1][2 * half + 1];
            for (int row = -half; row <= half; row++) {
                for (int column = -half; column <= half; column++) {
                    int far = Math.max(Math.abs(row), Math.abs(column)), near = Math.min(Math.abs(row), Math.abs(column));
                    char part = ' ';
                    if (far == 0) {
                        part = y == 0 ? 'C' : y == body + mast ? 'L' : y <= coils ? 'W' : 'B';
                    } else if (far == 1 && y >= 1 && y <= coils) {
                        part = 'W';
                    } else if (platform) {
                        part = far <= wide + 1 && (far >= wide || y == body) ? 'S' : ' ';
                    } else if (height < body && near >= wide && (far == wide || wide < before && far <= before)) { // where a leg bends, its parts still touch
                        part = wide > 1 ? 'B' : 'S';
                    } else if (height < body && far == wide && (y > platforms[0] || near > (wide - 1) * Math.sqrt(1 - Mth.square((double) y / platforms[0])) + 0.5)) {
                        part = 'S';
                    }
                    layer[half + row][half + column] = part;
                }
            }
            before = wide;
            pattern.layer(Arrays.stream(layer).map(String::new).toArray(String[]::new));
        }
        return pattern.controller('C').block('B', () -> Blocks.COPPER_BLOCK).block('S', ModBlocks.COPPER_SCAFFOLDING).block('L', () -> Blocks.LIGHTNING_ROD)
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
