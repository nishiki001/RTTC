package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** At the bottom of a volcano's lake. Nobody can break it, but a block on top of it keeps it quiet. */
public class VolcanicVentBlock extends Block implements EntityBlock {
    public static final BooleanProperty ERUPTING = BooleanProperty.create("erupting");

    public VolcanicVentBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ERUPTING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ERUPTING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VolcanicVentBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.VOLCANIC_VENT.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> VolcanicVentBlockEntity.clientTick(l, pos, s) : (l, pos, s, be) -> ((VolcanicVentBlockEntity) be).serverTick((ServerLevel) l);
    }
}
