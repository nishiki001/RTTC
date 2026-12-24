package io.github.nishiki001.rttc.content.carousel;

import io.github.nishiki001.rttc.kinetic.KineticBlock;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The post in the middle of a carousel, with the shaft below it. Everything around it is only drawn, so one can walk up to the horses. */
public class CarouselBlock extends KineticBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 16, 12);

    public CarouselBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == Direction.DOWN;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Onto the nearest horse that is free. Sneaking shows the power. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof CarouselBlockEntity carousel && !player.isSecondaryUseActive() && !player.isPassenger()) {
            if (level.isClientSide || carousel.take(player)) {
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return KineticStatus.use(level, pos, player);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CarouselBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.CAROUSEL.get() ? null : level.isClientSide ? (l, pos, s, be) -> ((CarouselBlockEntity) be).clientTick() : (l, pos, s, be) -> ((CarouselBlockEntity) be).serverTick();
    }
}
