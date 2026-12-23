package io.github.nishiki001.rttc.content.fusion;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A ring of titanium with bands of coils around it, and a column of coils in its middle. */
public class FusionReactorBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the middle of the ring to where the plasma is. */
    public static final int RADIUS = 4;
    /** How far the ring reaches from its middle, in blocks. */
    private static final int REACH = 5, LAYERS = 4;
    public static final MultiblockPattern PATTERN = pattern();

    public FusionReactorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    /** Round things are easier to calculate than to type. */
    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y < LAYERS; y++) {
            String[] rows = new String[2 * REACH + 2];
            for (int row = 0; row < rows.length; row++) {
                StringBuilder symbols = new StringBuilder();
                for (int x = -REACH; x <= REACH; x++) {
                    int z = row - REACH; // to the front
                    symbols.append(y == 0 && x == 0 && z > REACH ? 'C' : part(x, y, z));
                }
                rows[row] = symbols.toString();
            }
            pattern.layer(rows);
        }
        return pattern.controller('C').block('S', ModBlocks.TITANIUM_SHELL).block('N', ModBlocks.FUSION_COIL).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).clear('.')
                .wall('H', ModBlocks.TITANIUM_SHELL, List.of(ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.BANK_TERMINAL)).build();
    }

    /** The ring is three wide and three high, and hollow. */
    private static char part(int x, int y, int z) {
        double far = Math.sqrt(x * x + z * z);
        if (far <= 1) {
            return 'N';
        }
        if (y > 2 || far < RADIUS - 1.5 || far >= RADIUS + 1.5) {
            return ' ';
        }
        boolean outside = far >= RADIUS + 0.5, inside = far < RADIUS - 0.5;
        if (y == 1 && !outside && !inside) {
            return '.';
        }
        if (x == 0 || z == 0 || Math.abs(x) == Math.abs(z)) {
            return 'N';
        }
        return y == 0 && outside ? 'H' : y == 1 && outside || y == 2 && !outside && !inside ? 'G' : 'S';
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(FusionReactorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FusionReactorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FusionReactorBlockEntity reactor) {
            Block.popResource(level, pos, reactor.lithium.takeAll());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0) {
            level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.2F, 0.5F + random.nextFloat() * 0.1F, false);
        }
    }
}
