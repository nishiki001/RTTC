package io.github.nishiki001.rttc.content.bees;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A house of glass around one large comb, for four swarms. With power it makes its own weather. */
public class GrandApiaryBlock extends HiveBlock implements MultiblockController {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WPPPW", "WPPPW", "WPPPW", "WWCWW")
            .layer("BGGGB", "GHHHG", "GHHHG", "GHHHG", "BGGGB")
            .layer("BGGGB", "GHHHG", "GHHHG", "GHHHG", "BGGGB")
            .layer("PPPPP", "PPPPP", "PPPPP", "PPPPP", "PPPPP")
            .layer("     ", " PPP ", " PPP ", " PPP ", "     ")
            .controller('C').block('P', ModBlocks.TREATED_PLANKS).block('B', ModBlocks.BRONZE_CASING).block('H', () -> Blocks.HONEYCOMB_BLOCK)
            .block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS)
            .wall('W', ModBlocks.TREATED_PLANKS, List.of(ModBlocks.ENERGY_HATCH, ModBlocks.ITEM_HATCH))
            .build();
    /** From the controller to the middle. */
    private static final int MIDDLE = 2;

    public GrandApiaryBlock(Properties properties) {
        super(HiveTier.GRAND_APIARY, properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(GrandApiaryBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrandApiaryBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && !MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))) {
            return InteractionResult.CONSUME;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** All around it. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BUSY)) {
            BlockPos middle = pos.relative(state.getValue(FACING).getOpposite(), MIDDLE);
            for (int i = 0; i < HiveTier.GRAND_APIARY.swarms; i++) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                WildNestBlock.swarm(level, middle.relative(side, MIDDLE + 1).relative(side.getClockWise(), random.nextInt(2 * MIDDLE + 1) - MIDDLE).above(random.nextInt(4)), random);
            }
        }
    }
}
