package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Stands in front of a derrick, in which the drill goes down. What it digs comes out at the front. */
public class DrillBlock extends FacingMachineBlock implements MultiblockController {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BBB", "B.B", "BBB", " C ")
            .layer("L L", " . ", "L L", "   ")
            .layer("L L", " . ", "L L", "   ")
            .layer("LBL", "BIB", "LBL", "   ")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).block('L', () -> Blocks.IRON_BARS).block('I', () -> Blocks.IRON_BLOCK).clear('.')
            .build();

    public DrillBlock(Properties properties) {
        super(properties);
    }

    /** Also from above. */
    @Override
    public boolean connects(BlockState state, Direction side) {
        return side != state.getValue(FACING);
    }

    /** The open middle of the derrick, over the hole. */
    public static BlockPos hole(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel server && !MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))) {
            return InteractionResult.CONSUME;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.DRILL.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((DrillBlockEntity) be).clientTick() : (l, pos, s, be) -> ((DrillBlockEntity) be).serverTick();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DrillBlockEntity drill) {
            drill.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
