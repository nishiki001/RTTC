package io.github.nishiki001.rttc.content.games;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BowlingBallItem extends Item {
    /** In blocks a tick, less than a block so that it can't jump over the pins, and how much it goes to the side by chance. */
    private static final double SPEED = 0.7, SPREAD = 0.006;
    /** In front of the feet, and above them. */
    private static final double AHEAD = 0.6, ABOVE = 0.4;
    private static final int COOLDOWN = 20;

    public BowlingBallItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 way = Vec3.directionFromRotation(0, player.getYRot() + (float) Math.toDegrees(level.random.nextGaussian() * SPREAD));
        Vec3 from = player.position().add(way.scale(AHEAD)).add(0, ABOVE, 0);
        if (!level.noCollision(AABB.ofSize(from.add(0, BowlingBall.SIZE / 2, 0), BowlingBall.SIZE, BowlingBall.SIZE, BowlingBall.SIZE))) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(new BowlingBall(level, player, from, way.scale(SPEED)));
        }
        level.playSound(player, player.blockPosition(), SoundEvents.WOOD_FALL, SoundSource.PLAYERS, 1, 0.6F);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
