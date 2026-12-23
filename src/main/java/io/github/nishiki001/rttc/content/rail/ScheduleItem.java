package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Right-click to write it, right-click a locomotive to put it in. */
public class ScheduleItem extends Item {
    static final StreamCodec<RegistryFriendlyByteBuf, List<String>> NAMES = ByteBufCodecs.stringUtf8(Stations.LONGEST).apply(ByteBufCodecs.list()).cast();

    public ScheduleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            List<String> names = Stations.all(server.server);
            Schedule schedule = stack.getOrDefault(ModDataComponents.SCHEDULE, Schedule.NONE);
            server.openMenu(new SimpleMenuProvider((id, inventory, who) -> new ScheduleMenu(id, inventory, stack, names, schedule), stack.getHoverName()), buffer -> {
                NAMES.encode(buffer, names);
                Schedule.STREAM_CODEC.encode(buffer, schedule);
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        stack.getOrDefault(ModDataComponents.SCHEDULE, Schedule.NONE).stops().forEach(stop -> lines.add(Component.literal(stop.station() + ": ").append(stop.leave().text()).withStyle(ChatFormatting.GRAY)));
    }
}
