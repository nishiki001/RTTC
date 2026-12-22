package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Stands with its back to a {@link BoilerBlock} and turns the shaft at its front. */
public class SteamEngineBlock extends FacingMachineBlock {
    public SteamEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    /** Against a boiler it faces away from it; otherwise the shaft comes out towards the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        boolean boiler = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite())).getBlock() instanceof BoilerBlock;
        return boiler && face.getAxis().isHorizontal() ? defaultBlockState().setValue(FACING, face) : super.getStateForPlacement(context);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamEngineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.STEAM_ENGINE.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((SteamEngineBlockEntity) be).clientTick() : (l, pos, s, be) -> ((SteamEngineBlockEntity) be).serverTick();
    }
}
