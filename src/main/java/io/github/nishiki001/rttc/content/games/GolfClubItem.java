package io.github.nishiki001.rttc.content.games;

import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Hold it longer for a harder stroke. Sneaking lifts the ball over what is in the way. */
public class GolfClubItem extends Item {
    static final double REACH = 2;
    /** Ticks until it is as hard as can be. */
    static final int FULL = 30;
    /** In blocks a tick: less than a block, and what is left of it for a ball that flies. */
    private static final double HARDEST = 0.6, CHIP = 0.6, UP = 0.12, UP_MORE = 0.3;
    private static final int LONG = 72000, STEPS = 10, DOT_INTERVAL = 3, DOTS = 12;
    private static final double DOT = 0.35;
    private static final DustParticleOptions CHALK = new DustParticleOptions(new Vector3f(1, 1, 1), 0.5F);

    public GolfClubItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        GolfBall ball = GolfBall.of(player, REACH);
        if (ball == null || !ball.isStill()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.rttc.golf." + (ball == null ? "no_ball" : "rolls")), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    /** From 0 to 1. */
    private double power(ItemStack stack, LivingEntity player, int left) {
        return Math.min(1, (getUseDuration(stack, player) - left) / (double) FULL);
    }

    private static Vec3 way(LivingEntity player) {
        return Vec3.directionFromRotation(0, player.getYRot());
    }

    /** Shows whoever plays how hard and where to. */
    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int left) {
        if (!level.isClientSide || !(entity instanceof Player player) || !player.isLocalPlayer()) {
            return;
        }
        double power = power(stack, player, left);
        int steps = (int) Math.round(power * STEPS);
        player.displayClientMessage(Component.literal("▮".repeat(steps) + "▯".repeat(STEPS - steps)), true);
        GolfBall ball = left % DOT_INTERVAL == 0 ? GolfBall.of(player, REACH) : null;
        for (int i = 1; ball != null && i <= 2 + power * DOTS; i++) {
            Vec3 dot = ball.position().add(way(player).scale(i * DOT));
            level.addParticle(CHALK, dot.x, dot.y + GolfBall.SIZE / 2, dot.z, 0, 0, 0);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int left) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        GolfBall ball = GolfBall.of(player, REACH);
        double power = power(stack, player, left);
        if (ball == null || !ball.isStill() || power <= 0) {
            return;
        }
        boolean chip = player.isSecondaryUseActive();
        ball.hit(way(player).scale(HARDEST * power * (chip ? CHIP : 1)).add(0, chip ? UP + UP_MORE * power : 0, 0));
        level.playSound(null, ball, SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.6F, 1.5F);
        player.swing(player.getUsedItemHand(), true);
        player.displayClientMessage(Component.translatable("message.rttc.golf.stroke", ball.strokes()), true);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return LONG;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}
