package io.github.nishiki001.rttc.content.nuclear;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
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

/** The controller: water in at the back, steam out of the top. A redstone signal shuts it down, and a comparator reads the heat. */
public class ReactorBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** How wide they are, and how many places a row of their core has. */
    static final int[] WIDTHS = {3, 5, 7};
    private static final List<MultiblockPattern> SIZES = List.of(
            pattern(MultiblockPattern.builder()
                    .layer("RRR", "RRR", "RRR")
                    .layer("RHR", "G.G", "RCR")
                    .layer("RRR", "RHR", "RRR")),
            pattern(MultiblockPattern.builder()
                    .layer("RRRRR", "RRRRR", "RRRRR", "RRRRR", "RRRRR")
                    .layer("RGHGR", "G...G", "G...G", "G...G", "RGCGR")
                    .layer("RGGGR", "G...G", "G...G", "G...G", "RGGGR")
                    .layer("RRRRR", "RRRRR", "RRHRR", "RRRRR", "RRRRR")),
            pattern(MultiblockPattern.builder()
                    .layer("RRRRRRR", "RRRRRRR", "RRRRRRR", "RRRRRRR", "RRRRRRR", "RRRRRRR", "RRRRRRR")
                    .layer("RGGHGGR", "G.....G", "G.....G", "G.....G", "G.....G", "G.....G", "RGGCGGR")
                    .layer("RGGGGGR", "G.....G", "G.....G", "G.....G", "G.....G", "G.....G", "RGGGGGR")
                    .layer("RGGGGGR", "G.....G", "G.....G", "G.....G", "G.....G", "G.....G", "RGGGGGR")
                    .layer("RRRRRRR", "RRRRRRR", "RRRRRRR", "RRRHRRR", "RRRRRRR", "RRRRRRR", "RRRRRRR")));

    public ReactorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ReactorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    private static MultiblockPattern pattern(MultiblockPattern.Builder layers) {
        return layers.controller('C').block('R', ModBlocks.REACTOR_CASING).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).block('H', ModBlocks.FLUID_HATCH).clear('.').build();
    }

    static MultiblockPattern size(int width) {
        return SIZES.get(width / 2 - 1);
    }

    static BlockPos waterHatch(BlockState state, BlockPos pos, int width) {
        return pos.relative(state.getValue(FACING).getOpposite(), width - 1);
    }

    static BlockPos steamHatch(BlockState state, BlockPos pos, int width) {
        return middle(state, pos, width).above(width / 2);
    }

    /** At the bottom of the core. */
    public static BlockPos middle(BlockState state, BlockPos pos, int width) {
        return pos.relative(state.getValue(FACING).getOpposite(), width / 2);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReactorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))
                && level.getBlockEntity(pos) instanceof ReactorBlockEntity reactor) {
            reactor.measure();
            player.openMenu(reactor, buffer -> buffer.writeByte(reactor.width()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(8) == 0 && level.getBlockEntity(pos) instanceof ReactorBlockEntity reactor) {
            level.playLocalSound(middle(state, pos, reactor.width()), SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1, 0.6F, false);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ReactorBlockEntity reactor ? reactor.signal() : 0;
    }
}
