package io.github.nishiki001.rttc.content.comfort;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;

/** A bed for on the way: one still comes back to the bed at home. */
public class SleepingBagBlock extends BedBlock {
    /** How high somebody lies in it. */
    public static final double LYING = 5 / 16.0;
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 3, 16);

    public SleepingBagBlock(Properties properties) {
        super(DyeColor.GREEN, properties);
    }

    public double lying() {
        return LYING;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Vanilla's only draws a bed. */
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    /** Sneaking rolls it up. Where beds explode, it just doesn't work. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            if (state.getValue(OCCUPIED) || !player.mayBuild()) {
                return InteractionResult.PASS;
            }
            BlockPos head = state.getValue(PART) == BedPart.HEAD ? pos : pos.relative(state.getValue(FACING)); // the foot goes with it and drops nothing
            if (!level.isClientSide && level.getBlockState(head).is(this) && level.removeBlock(head, false) && !player.hasInfiniteMaterials()) {
                player.getInventory().placeItemBackInInventory(asItem().getDefaultInstance());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!canSetSpawn(level)) {
            player.displayClientMessage(Component.translatable("message.rttc.sleeping_bag.not_here"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** No springs in it. */
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 1, entity.damageSources().fall());
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0, 1));
    }

    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.getNewSpawn() != null && !event.isForced() && event.getEntity() instanceof ServerPlayer player && player.level().dimension() == event.getSpawnLevel()
                && player.level().getBlockState(event.getNewSpawn()).getBlock() instanceof SleepingBagBlock) {
            event.setCanceled(true);
        }
    }
}
