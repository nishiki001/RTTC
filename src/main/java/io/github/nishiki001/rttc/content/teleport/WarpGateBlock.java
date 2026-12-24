package io.github.nishiki001.rttc.content.teleport;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** In the right foot of an upright ring that people walk and drive through, see {@link WarpGateBlockEntity}. The ring's lowest layer lies in the ground. */
public class WarpGateBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** The layer of the ring's middle, the controller's place seen from there, and how far the ring reaches. */
    private static final int MIDDLE = 4, ASIDE = 5, OUTSIDE = 6;
    /** From the middle of the ring to the edge of what glows: a bit into the coils, whose inner edge has corners. */
    public static final float RADIUS = 4.9F;
    /** From the ground to the middle of the ring, and to the highest place inside. */
    public static final float TO_MIDDLE = MIDDLE - 0.5F;
    static final int HIGH = 8;
    public static final MultiblockPattern PATTERN = pattern();

    public WarpGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    /** Round things are easier to calculate than to type. */
    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y <= MIDDLE + OUTSIDE; y++) {
            String[] rows = new String[3];
            for (int row = 0; row < rows.length; row++) {
                StringBuilder symbols = new StringBuilder();
                for (int x = -OUTSIDE; x <= OUTSIDE; x++) {
                    symbols.append(row == 2 && x == ASIDE && y == 1 ? 'C' : part(x, y, row == 1));
                }
                rows[row] = symbols.toString();
            }
            pattern.layer(rows);
        }
        return pattern.controller('C').block('N', ModBlocks.FUSION_COIL).clear('.').wall('S', ModBlocks.TITANIUM_SHELL, List.of(ModBlocks.BANK_TERMINAL)).build();
    }

    private static char part(int x, int y, boolean inside) {
        double far = Math.sqrt(Mth.square(x) + Mth.square(y - MIDDLE));
        if (y == 0 ? Math.abs(x) <= ASIDE : far > 5.4 && far <= 6.5) {
            return 'S';
        }
        return y == 0 || far > 5.4 || !inside ? ' ' : far > 4.5 ? 'N' : '.';
    }

    /** On the ground in the middle of the ring. */
    public static Vec3 middle(BlockPos controller, Direction facing) {
        Direction back = facing.getOpposite();
        return Vec3.atBottomCenterOf(controller.relative(back).relative(back.getCounterClockWise(), ASIDE));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(WarpGateBlock::new);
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
        return new WarpGateBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
