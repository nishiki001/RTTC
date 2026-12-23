package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Drives the {@link Extractor} at its mouth. Without one it takes things out of what is there and pushes them out at the other end. Shafts connect to the four sides in between. */
public class ActuatorBlock extends DirectionalMachineBlock {
    /** FACING is where the mouth is. */
    public ActuatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side.getAxis() != state.getValue(FACING).getAxis();
    }

    /** Whether it is an actuator whose mouth is at that side. */
    static boolean drives(BlockState state, Direction side) {
        return state.getBlock() instanceof ActuatorBlock && state.getValue(FACING) == side;
    }

    /** With the mouth on what the player clicks. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    /** Sneaking sets the force; otherwise it says how it is doing, like everything on a shaft. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ActuatorBlockEntity actuator) {
            actuator.nextForce();
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 0.6F);
            player.displayClientMessage(actuator.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ActuatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.ACTUATOR.get()) {
            return null;
        }
        return level.isClientSide ? (l, pos, s, be) -> ((ActuatorBlockEntity) be).clientTick() : (l, pos, s, be) -> ((ActuatorBlockEntity) be).serverTick();
    }
}
