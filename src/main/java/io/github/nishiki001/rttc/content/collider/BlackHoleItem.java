package io.github.nishiki001.rttc.content.collider;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

/** For throwing, see {@link BlackHole}. */
public class BlackHoleItem extends Item implements ProjectileItem {
    private static final int COOLDOWN = 20;
    private static final float SPEED = 1.2F;

    public BlackHoleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 0.5F, 0.4F);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        if (!level.isClientSide) {
            BlackHole hole = new BlackHole(level, player.getX(), player.getEyeY() - 0.1, player.getZ(), stack);
            hole.setOwner(player);
            hole.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, SPEED, 0);
            level.addFreshEntity(hole);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new BlackHole(level, pos.x(), pos.y(), pos.z(), stack);
    }
}
