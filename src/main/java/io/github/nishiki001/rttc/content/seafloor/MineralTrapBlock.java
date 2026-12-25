package io.github.nishiki001.rttc.content.seafloor;

import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The hood for a {@link SmokerVentBlock}, with a filter in it. */
public class MineralTrapBlock extends SteamHoodBlock {
    public MineralTrapBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SteamHoodBlock> codec() {
        return simpleCodec(MineralTrapBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MineralTrapBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.MINERAL_TRAP.get(), (l, pos, s, trap) -> trap.serverTick());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MineralTrapBlockEntity trap) {
            trap.drop();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
