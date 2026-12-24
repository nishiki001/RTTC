package io.github.nishiki001.rttc.content.snow;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Throws the snowballs one carries as long as the button is held, and makes more out of blocks of snow. */
public class SnowballGunItem extends Item {
    /** Ticks. */
    static final int INTERVAL = 3;
    private static final int FOREVER = 72000, BALLS_IN_BLOCK = 4;
    private static final float SPEED = 2, SPREAD = 2;

    public SnowballGunItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return FOREVER;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return hasSnow(player) ? ItemUtils.startUsingInstantly(level, player, hand) : InteractionResultHolder.fail(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int left) {
        if (level.isClientSide || !(entity instanceof Player player) || (FOREVER - left) % INTERVAL != 0) {
            return;
        }
        if (!takeBall(player)) {
            player.stopUsingItem();
            return;
        }
        Snowball ball = new Snowball(level, player);
        ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, SPEED, SPREAD);
        level.addFreshEntity(ball);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.8F + level.random.nextFloat() * 0.3F);
    }

    private static boolean hasSnow(Player player) {
        return player.hasInfiniteMaterials() || find(player.getInventory(), Items.SNOWBALL) != null || find(player.getInventory(), Items.SNOW_BLOCK) != null;
    }

    private static boolean takeBall(Player player) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        ItemStack balls = find(player.getInventory(), Items.SNOWBALL);
        if (balls != null) {
            balls.shrink(1);
            return true;
        }
        ItemStack block = find(player.getInventory(), Items.SNOW_BLOCK);
        if (block == null) {
            return false;
        }
        block.shrink(1);
        player.getInventory().placeItemBackInInventory(new ItemStack(Items.SNOWBALL, BALLS_IN_BLOCK - 1));
        return true;
    }

    /** Null if there is none. */
    @Nullable
    private static ItemStack find(Inventory inventory, Item item) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(item)) {
                return inventory.getItem(i);
            }
        }
        return null;
    }
}
