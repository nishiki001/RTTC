package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Click one warp gate or end of a space elevator, then the other: from then on they lead to each other. */
public class LinkingToolItem extends Item {
    public LinkingToolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** First, because the block would open its screen. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        BlockEntity block = context.getLevel().getBlockEntity(context.getClickedPos());
        Pointing first = first(context.getLevel(), stack);
        if (!(block instanceof Linkable) && !(block instanceof Pointing) && first == null) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            GlobalPos here = here(level, context.getClickedPos());
            String message;
            if (block instanceof Pointing) {
                stack.set(ModDataComponents.LINK, here);
                message = "message.rttc.relay.first";
            } else if (first != null) {
                stack.remove(ModDataComponents.LINK);
                message = first.pointTo(level, here);
            } else {
                message = link(level, stack, here, (Linkable) block);
            }
            Player player = context.getPlayer();
            if (player != null) {
                player.displayClientMessage(Component.translatable(message), true);
            }
            level.playSound(null, context.getClickedPos(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** What was clicked before, if that leads to any block. Never loads anything. */
    @Nullable
    private static Pointing first(Level level, ItemStack tool) {
        GlobalPos first = tool.get(ModDataComponents.LINK);
        return first != null && first.dimension() == level.dimension() && level.isLoaded(first.pos()) && level.getBlockEntity(first.pos()) instanceof Pointing pointing ? pointing : null;
    }

    private static GlobalPos here(ServerLevel level, BlockPos pos) {
        return GlobalPos.of(level.dimension(), pos);
    }

    /** Returns what to tell the player. */
    static String link(ServerLevel level, ItemStack tool, GlobalPos here, Linkable clicked) {
        GlobalPos first = tool.get(ModDataComponents.LINK);
        if (first == null || first.equals(here)) {
            tool.set(ModDataComponents.LINK, here);
            return "message.rttc.linking_tool.first";
        }
        tool.remove(ModDataComponents.LINK);
        Linkable other = at(level, first);
        if (other == null) {
            return "message.rttc.linking_tool.gone";
        }
        if (!clicked.fits(other) || !other.fits(clicked)) {
            return "message.rttc.linking_tool.not_fitting";
        }
        leave(level, clicked, here);
        leave(level, other, first);
        clicked.setTarget(first);
        other.setTarget(here);
        return "message.rttc.linking_tool.linked";
    }

    /** The one it led to so far shouldn't lead back to it any more. */
    private static void leave(ServerLevel level, Linkable end, GlobalPos here) {
        Linkable old = end.target() == null ? null : at(level, end.target());
        if (old != null && here.equals(old.target())) {
            old.setTarget(null);
        }
    }

    /** Loads the place if it has to, but only for a player's click. */
    @Nullable
    private static Linkable at(ServerLevel level, GlobalPos pos) {
        ServerLevel there = level.getServer().getLevel(pos.dimension());
        return there != null && there.getBlockEntity(pos.pos()) instanceof Linkable end ? end : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        GlobalPos link = stack.get(ModDataComponents.LINK);
        if (link != null) {
            lines.add(Component.translatable("tooltip.rttc.linking_tool", link.pos().getX(), link.pos().getY(), link.pos().getZ()).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.LINK);
    }
}
