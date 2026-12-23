package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Trains wait on it, see {@link Train}. A name tag gives it a name, for a {@link Schedule}. */
public class StationRailBlock extends StraightRailBlock {
    public StationRailBlock(Properties properties) {
        super(NORMAL, properties);
    }

    @Override
    protected MapCodec<? extends BaseRailBlock> codec() {
        return simpleCodec(StationRailBlock::new);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Component name = stack.is(Items.NAME_TAG) ? stack.get(DataComponents.CUSTOM_NAME) : null;
        if (name == null || !player.mayBuild()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            Stations.of(server).name(pos, name.getString());
            level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1, 1);
            tell(server, pos, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            tell(server, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void tell(ServerLevel level, BlockPos pos, Player player) {
        String name = Stations.of(level).name(pos);
        player.displayClientMessage(name == null ? Component.translatable("message.rttc.station.no_name") : Component.translatable("message.rttc.station.name", name), true);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (level instanceof ServerLevel server && !next.is(this) && Stations.of(server).name(pos) != null) {
            Stations.of(server).name(pos, "");
        }
    }
}
