package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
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

/** Click one teleporter, then the other: from then on they lead to each other. */
public class LinkingToolItem extends Item {
    public LinkingToolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof TeleporterBlockEntity teleporter)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            String message = link(level, context.getItemInHand(), teleporter);
            Player player = context.getPlayer();
            if (player != null) {
                player.displayClientMessage(Component.translatable(message), true);
            }
            level.playSound(null, context.getClickedPos(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** Returns what to tell the player. */
    static String link(ServerLevel level, ItemStack tool, TeleporterBlockEntity teleporter) {
        GlobalPos here = GlobalPos.of(level.dimension(), teleporter.getBlockPos()), first = tool.get(ModDataComponents.LINK);
        if (first == null || first.equals(here)) {
            tool.set(ModDataComponents.LINK, here);
            return "message.rttc.linking_tool.first";
        }
        tool.remove(ModDataComponents.LINK);
        TeleporterBlockEntity other = at(level, first);
        if (other == null) {
            return "message.rttc.teleporter.gone";
        }
        leave(level, teleporter, here);
        leave(level, other, first);
        teleporter.setTarget(first);
        other.setTarget(here);
        return "message.rttc.linking_tool.linked";
    }

    /** The one it led to so far shouldn't lead back to it any more. */
    private static void leave(ServerLevel level, TeleporterBlockEntity teleporter, GlobalPos here) {
        TeleporterBlockEntity old = teleporter.target() == null ? null : at(level, teleporter.target());
        if (old != null && here.equals(old.target())) {
            old.setTarget(null);
        }
    }

    /** Loads the place if it has to, but only for a player's click. */
    private static TeleporterBlockEntity at(ServerLevel level, GlobalPos pos) {
        ServerLevel there = level.getServer().getLevel(pos.dimension());
        return there != null && there.getBlockEntity(pos.pos()) instanceof TeleporterBlockEntity teleporter ? teleporter : null;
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
