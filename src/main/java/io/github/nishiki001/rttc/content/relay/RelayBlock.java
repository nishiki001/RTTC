package io.github.nishiki001.rttc.content.relay;

import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** The six sides of another block once more. */
public class RelayBlock extends ElectricBlock {
    /** Pipes and cables look again whenever this changes. */
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");

    public RelayBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LINKED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(RelayBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LINKED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RelayBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player.getMainHandItem().isEmpty() && level.getBlockEntity(pos) instanceof RelayBlockEntity relay) {
            relay.showWay(server);
        }
        return Described.use(level, pos, player);
    }
}
