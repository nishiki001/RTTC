package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The way home, for people and for freight. Nobody can break it, or somebody would be stuck up there. */
public class ReturnCapsuleBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);

    public ReturnCapsuleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(ReturnCapsuleBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReturnCapsuleBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.RETURN_CAPSULE.get(), (l, pos, s, capsule) -> capsule.serverTick());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer traveller && level.getBlockEntity(pos) instanceof ReturnCapsuleBlockEntity capsule) {
            Container freight = capsule.freight();
            if (player.isSecondaryUseActive() && freight != null) {
                player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ChestMenu(MenuType.GENERIC_9x3, id, inventory, freight, FreightHolds.ROWS) {
                    @Override
                    public boolean stillValid(Player user) {
                        return Container.stillValidBlockEntity(capsule, user);
                    }
                }, Component.translatable("container.rttc.freight")));
            } else {
                Moon.goHome(traveller, capsule.home());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A signal that can be seen from far away. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 4; i++) {
            level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, pos.getX() + 0.5, pos.getY() + 1.2 + 12 * random.nextDouble(), pos.getZ() + 0.5, 0, 0.1, 0);
        }
    }
}
