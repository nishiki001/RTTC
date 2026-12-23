package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.content.gear.ChargedItem;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Brings whoever holds it to a teleporter, from anywhere. The teleporter itself needs no power for that. */
public class RecallDeviceItem extends ChargedItem {
    /** Enough for the longest way, twice. */
    public static final int CAPACITY = 2 * TeleporterBlockEntity.MOST;
    private static final int HOLD = 40, HUM = 8;

    public RecallDeviceItem(Properties properties) {
        super(CAPACITY, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof TeleporterBlockEntity)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            context.getItemInHand().set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), context.getClickedPos().immutable()));
            tell(context.getPlayer(), "message.rttc.recall_device.linked");
            level.playSound(null, context.getClickedPos(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String problem = problem(level, player, stack);
        if (problem != null) {
            if (!level.isClientSide) {
                tell(player, problem);
            }
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    private static String problem(Level level, Player player, ItemStack stack) {
        GlobalPos link = stack.get(ModDataComponents.LINK);
        return link == null ? "message.rttc.recall_device.not_linked" : !player.hasInfiniteMaterials() && EnergyItem.energy(stack) < cost(level, player, link) ? "message.rttc.recall_device.no_power" : null;
    }

    private static int cost(Level level, Player player, GlobalPos link) {
        return TeleporterBlockEntity.cost(GlobalPos.of(level.dimension(), player.blockPosition()), link);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (level instanceof ServerLevel server && left % HUM == 0) {
            server.sendParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 1, user.getZ(), 20, 0.3, 0.5, 0.3, 0.5);
            level.playSound(null, user.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.6F, 1.5F - left / 50F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof ServerPlayer player && problem(level, player, stack) == null) {
            GlobalPos link = stack.get(ModDataComponents.LINK);
            int cost = cost(level, player, link);
            String problem = go(player, link);
            if (problem != null) {
                tell(player, problem);
            } else if (!player.hasInfiniteMaterials()) {
                EnergyItem.drain(stack, cost);
            }
        }
        return stack;
    }

    /** Loads the place, as a portal does. Returns what is wrong, or null. */
    static String go(Player player, GlobalPos link) {
        ServerLevel there = player.getServer().getLevel(link.dimension());
        if (there == null || !(there.getBlockEntity(link.pos()) instanceof TeleporterBlockEntity teleporter)) {
            return "message.rttc.teleporter.gone";
        }
        return teleporter.receive(player) ? null : "message.rttc.teleporter.blocked";
    }

    private static void tell(Player player, String message) {
        if (player != null) {
            player.displayClientMessage(Component.translatable(message), true);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return HOLD;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        GlobalPos link = stack.get(ModDataComponents.LINK);
        if (link != null) {
            lines.add(Component.translatable("tooltip.rttc.linking_tool", link.pos().getX(), link.pos().getY(), link.pos().getZ()).withStyle(ChatFormatting.GRAY));
        }
    }
}
