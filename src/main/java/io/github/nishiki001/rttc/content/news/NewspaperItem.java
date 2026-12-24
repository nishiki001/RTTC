package io.github.nishiki001.rttc.content.news;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

/** Has the contents of a written book, so the screen of those shows it. Lecterns only know vanilla's own. */
public class NewspaperItem extends WrittenBookItem {
    public NewspaperItem(Properties properties) {
        super(properties);
    }

    /** Vanilla only opens its own book. One that wasn't printed, from the creative inventory, is today's. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer reader) {
            if (!stack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
                News.of(reader.server).print(reader.server, stack);
                reader.containerMenu.broadcastChanges();
            }
            reader.connection.send(new ClientboundOpenBookPacket(hand));
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getDescription();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        WrittenBookContent content = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content != null) {
            lines.add(Component.translatable("newspaper.rttc.day", content.title().raw()).withStyle(ChatFormatting.GRAY));
        }
    }
}
