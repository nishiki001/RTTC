package io.github.nishiki001.rttc.content.steam;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The controller of a big boiler: water goes in at the back, steam comes out of the top. */
public class LargeBoilerBlock extends BoilerBlock implements MultiblockController {
    public final BoilerTier tier;
    private final MapCodec<LargeBoilerBlock> codec;

    public LargeBoilerBlock(BoilerTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = simpleCodec(p -> new LargeBoilerBlock(tier, p));
    }

    @Override
    public MultiblockPattern multiblock() {
        return this.tier.pattern;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return this.codec;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeBoilerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel server && !MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))) {
            return InteractionResult.CONSUME;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** The hatch in the middle of the top layer. */
    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above(3);
    }

    static BlockPos waterHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    protected BlockPos vent(BlockState state, BlockPos pos) {
        return steamHatch(state, pos).above();
    }
}
