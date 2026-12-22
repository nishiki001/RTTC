package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The controller of a boiler of bronze casing: water goes in at the back, steam comes out of the top. */
public class LargeBoilerBlock extends BoilerBlock implements MultiblockController {
    public static final MapCodec<LargeBoilerBlock> CODEC = simpleCodec(LargeBoilerBlock::new);
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BHB", "BBB", "BCB")
            .layer("BBB", "B.B", "BBB")
            .layer("BBB", "BHB", "BBB")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public LargeBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeBoilerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof LargeBoilerBlockEntity boiler) {
            if (!boiler.isFormed()) {
                MultiblockFeedback.show(server, player, PATTERN, pos, state.getValue(FACING));
                return InteractionResult.CONSUME;
            }
            if (player instanceof ServerPlayer builder) {
                ModTriggers.MULTIBLOCK.get().trigger(builder, this);
            }
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** The hatch in the middle of the top layer. */
    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above(2);
    }

    static BlockPos waterHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    protected BlockPos vent(BlockState state, BlockPos pos) {
        return steamHatch(state, pos).above();
    }
}
