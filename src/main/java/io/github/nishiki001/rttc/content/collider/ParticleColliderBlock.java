package io.github.nishiki001.rttc.content.collider;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.bank.TerminalMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A tunnel in a ring, with a detector around it at the front. The controller is in the detector's floor. */
public class ParticleColliderBlock extends TerminalMachineBlock {
    /** From the middle to the controller, to the beam, and from the controller back to where the beams meet. */
    public static final int REACH = 12, RADIUS = 10, TO_DETECTOR = REACH - RADIUS;
    private static final int HEIGHT = 4, RIBS = 12;
    public static final MultiblockPattern PATTERN = pattern();

    public ParticleColliderBlock(Properties properties) {
        super(properties);
    }

    /** Round things are easier to calculate than to type. */
    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y < HEIGHT; y++) {
            String[] rows = new String[2 * REACH + 1];
            for (int z = -REACH; z <= REACH; z++) {
                StringBuilder row = new StringBuilder();
                for (int x = -REACH; x <= REACH; x++) {
                    row.append(y == 0 && x == 0 && z == REACH ? 'C' : part(x, y, z));
                }
                rows[z + REACH] = row.toString();
            }
            pattern.layer(rows);
        }
        return pattern.controller('C').clear('.').block('N', ModBlocks.FUSION_COIL).block('S', ModBlocks.TITANIUM_SHELL).wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
                .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH)).build();
    }

    private static char part(int x, int y, int z) {
        double fromBeam = Math.abs(Math.sqrt(x * x + z * z) - RADIUS);
        boolean detector = Math.abs(x) <= 3 && z >= RADIUS - 2, window = Math.abs(x) <= 1;
        char ring = isRib(x, z) ? 'N' : 'G';
        return switch (y) {
            case 0 -> detector || fromBeam < 2 ? 'W' : ' ';
            case 1 -> fromBeam < 0.8 ? '.' : detector ? window && z > RADIUS ? 'G' : 'S' : fromBeam < 2 ? ring : ' ';
            case 2 -> detector ? window && z >= RADIUS ? 'G' : 'S' : fromBeam < 1.5 ? ring : ' ';
            default -> detector && Math.abs(x) <= 2 && z >= RADIUS - 1 && z < REACH ? 'S' : ' ';
        };
    }

    /** The coils that bend the beam stand across it at the hours of a clock. */
    private static boolean isRib(int x, int z) {
        double hour = Math.atan2(z, x) * RIBS / (2 * Math.PI), off = (hour - Math.round(hour)) * 2 * Math.PI / RIBS;
        return Math.abs(Math.sin(off)) * Math.sqrt(x * x + z * z) < 0.75;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ParticleColliderBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ParticleColliderBlockEntity(pos, state);
    }
}
