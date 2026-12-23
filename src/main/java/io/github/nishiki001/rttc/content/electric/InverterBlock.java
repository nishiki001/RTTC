package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.DirectionalElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Between solar panels and cables, which don't connect to each other. Cables go to its front, panels to every other side. */
public class InverterBlock extends DirectionalElectricBlock {
    public InverterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(InverterBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InverterBlockEntity(pos, state);
    }

    /** Whether a panel at this side of it is connected. */
    static boolean takes(BlockState state, Direction side) {
        return side != state.getValue(FACING) && SolarField.connects(side.getOpposite());
    }

    /** The fields count their inverters. Also when it is only turned. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SOLAR_FIELDS).changed(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SOLAR_FIELDS).changed(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
