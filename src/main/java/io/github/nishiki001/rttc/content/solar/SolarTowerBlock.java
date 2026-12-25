package io.github.nishiki001.rttc.content.solar;

import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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

/** Collects the light of the heliostats around it at its top and makes steam with it. */
public class SolarTowerBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller to the middle, and how high the middle of the receiver and the lid are. */
    public static final int TO_MIDDLE = 2, RECEIVER_HEIGHT = 15;
    static final int LID = 17;
    private static final String[] SHAFT = {"     ", " WWW ", " W W ", " WWW ", "     "}, BLACK = {"     ", " BBB ", " B B ", " BBB ", "     "};
    public static final MultiblockPattern PATTERN = pattern();

    private static MultiblockPattern pattern() {
        MultiblockPattern.Builder builder = MultiblockPattern.builder().layer("MMIMM", "MMMMM", "OMMMO", "MMMMM", "MMCMM");
        for (int y = 1; y < LID; y++) {
            builder.layer(y < RECEIVER_HEIGHT - 1 ? SHAFT : BLACK);
        }
        return builder.layer("     ", " MMM ", " MMM ", " MMM ", "     ")
                .controller('C').block('M', ModBlocks.MACHINE_CASING).block('W', () -> Blocks.LIGHT_GRAY_CONCRETE, () -> Blocks.WHITE_CONCRETE).block('B', () -> Blocks.BLACK_CONCRETE)
                .block('I', ModBlocks.FLUID_HATCH).block('O', ModBlocks.FLUID_HATCH, ModBlocks.MACHINE_CASING).build();
    }

    public SolarTowerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SolarTowerBlock::new);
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

    static BlockPos middle(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), TO_MIDDLE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolarTowerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof SolarTowerBlockEntity tower) {
            tower.letGo(server);
            popResource(level, pos, tower.salt.takeAll());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
