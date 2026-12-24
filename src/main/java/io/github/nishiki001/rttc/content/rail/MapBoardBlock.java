package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A map of the railway, as large as one likes. */
public class MapBoardBlock extends WallBoardBlock {
    public static final MapCodec<MapBoardBlock> CODEC = simpleCodec(MapBoardBlock::new);
    private static final int INTERVAL = 20;

    public MapBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MapBoardBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MapBoardBlockEntity(pos, state);
    }

    /** Only the one that draws goes on. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof MapBoardBlockEntity board && board.look(level)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel && first(level, pos, state) instanceof BlockPos first && level.getBlockEntity(first) instanceof MapBoardBlockEntity board) {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new MapMenu(id, inventory, board), getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
