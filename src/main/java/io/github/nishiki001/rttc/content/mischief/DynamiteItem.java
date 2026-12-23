package io.github.nishiki001.rttc.content.mischief;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DynamiteItem extends Item {
    private static final double SPEED = 0.9;
    private static final int COOLDOWN = 10;
    private final boolean sticky;

    public DynamiteItem(Properties properties, boolean sticky) {
        super(properties);
        this.sticky = sticky;
    }

    /** Lights it and lets it fly this way. */
    Dynamite launch(Level level, Vec3 from, Vec3 way, @Nullable LivingEntity thrower) {
        Dynamite dynamite = new Dynamite(level, from, way.scale(SPEED), this.sticky, thrower);
        level.addFreshEntity(dynamite);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.TNT_PRIMED, SoundSource.NEUTRAL, 0.7F, 1.3F);
        return dynamite;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            launch(level, player.getEyePosition().add(0, -0.2, 0), player.getLookAngle(), player);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
