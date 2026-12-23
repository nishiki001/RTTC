package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Sneak and click what it should show, then hang it up somewhere else. */
public class DisplayBoardItem extends BlockItem {
    /** In blocks. */
    public static final int REACH = 64;

    public DisplayBoardItem(Properties properties) {
        super(ModBlocks.DISPLAY_BOARD.get(), properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        if (player == null || !player.isSecondaryUseActive() || stack.has(ModDataComponents.LINK)) {
            return super.useOn(context);
        }
        if (level instanceof ServerLevel server) {
            BlockPos pos = context.getClickedPos();
            boolean readable = Reading.of(server, pos) != null;
            if (readable) {
                stack.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), pos));
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5F, 1.5F);
            }
            player.displayClientMessage(Component.translatable(readable ? "message.rttc.display_board.first" : "message.rttc.gauge.nothing", REACH), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        GlobalPos link = stack.get(ModDataComponents.LINK);
        if (link != null && (link.dimension() != context.getLevel().dimension() || !link.pos().closerThan(context.getClickedPos(), REACH))) {
            if (!context.getLevel().isClientSide) {
                stack.remove(ModDataComponents.LINK);
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.rttc.display_board.too_far", REACH), true);
                }
            }
            return InteractionResult.FAIL;
        }
        InteractionResult result = super.place(context);
        if (result.consumesAction()) {
            stack.remove(ModDataComponents.LINK); // the others of the stack start anew
        }
        return result;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.LINK);
    }
}
