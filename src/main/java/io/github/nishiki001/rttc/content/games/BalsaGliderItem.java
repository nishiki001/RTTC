package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;

/** Hold it longer to throw it harder. It knows its longest flight. */
public class BalsaGliderItem extends Item {
    static final int RED = 0xFFC83A2E;
    /** In blocks a tick: from a push to one that turns a loop. */
    private static final double SOFT = 0.3, HARD = 0.75;
    /** Ticks until it is as hard as can be. */
    private static final int FULL = 20, LONG = 72000;
    private static final double TURNS = 0.25;

    public BalsaGliderItem(Properties properties) {
        super(properties);
    }

    public static int colour(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, RED);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int left) {
        if (!(entity instanceof Player player)) {
            return;
        }
        if (!level.isClientSide) {
            double power = Math.min(1, (LONG - left) / (double) FULL);
            level.addFreshEntity(new BalsaGlider(level, player, stack, SOFT + (HARD - SOFT) * power, (float) (level.random.nextGaussian() * TURNS)));
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.5F, 0.8F);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return LONG;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int best = stack.getOrDefault(ModDataComponents.BEST_FLIGHT, 0);
        if (best > 0) {
            lines.add(Component.translatable("tooltip.rttc.balsa_glider", best).withStyle(ChatFormatting.GRAY));
        }
    }
}
