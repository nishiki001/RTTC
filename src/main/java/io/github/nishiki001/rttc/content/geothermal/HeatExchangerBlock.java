package io.github.nishiki001.rttc.content.geothermal;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** The middle of the top of a cube, where the pipe of a {@link GeothermalWellBlock} ends. It does nothing by itself. */
public class HeatExchangerBlock extends HorizontalDirectionalBlock implements MultiblockController {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder().layer("BBB", "BBB", "BBB").layer("BBB", "BBB", "BBB").layer("BBB", "BCB", "BBB")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).build();
    /** How many blocks can touch it, without the pipe's. */
    static final int FACES = 6 * 9 - 1;
    /** Where the rock is as hot as it gets, in blocks above the bottom of the world, and how much of that is lost with each block above. */
    static final int HOTTEST = 16, COOLER = 2;

    public HeatExchangerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HeatExchangerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    /** Whether the world has a hot inside. Moons and the like have cooled down long ago. */
    static boolean isWarm(Level level) {
        return level.dimensionType().natural() && level.dimensionType().hasSkyLight() || level.dimensionType().ultraWarm();
    }

    /** What the rock and the lava around it give, in percent: up to 100 for being deep, and twice that with lava on all sides. */
    static int heat(Level level, BlockPos pos) {
        int rock = isWarm(level) ? Math.clamp(100 - COOLER * (pos.getY() - level.getMinBuildHeight() - HOTTEST), 0, 100) : 0;
        return rock + rock * lava(level, pos) / FACES;
    }

    private static int lava(Level level, BlockPos top) {
        int lava = 0;
        BlockPos middle = top.below();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Direction side : Direction.values()) {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    pos.setWithOffset(middle, side.getStepX() * 2, side.getStepY() * 2, side.getStepZ() * 2);
                    switch (side.getAxis()) {
                        case X -> pos.move(0, a, b);
                        case Y -> pos.move(a, 0, b);
                        case Z -> pos.move(a, b, 0);
                    }
                    if (level.isLoaded(pos) && level.getFluidState(pos).is(FluidTags.LAVA)) {
                        lava++;
                    }
                }
            }
        }
        return lava;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))) {
            player.displayClientMessage(Component.translatable("message.rttc.heat_exchanger", heat(level, pos), lava(level, pos), FACES), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
