package io.github.nishiki001.rttc.content.grapple;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Throws a {@link GrappleHook} at the block in view. */
public class GrapplingHookItem extends Item {
    /** In blocks. */
    public static final int REACH = 24;
    private static final int PAUSE = 10;

    public GrapplingHookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger() || player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            player.getCooldowns().addCooldown(this, PAUSE);
            if (shoot(server, player)) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                player.displayClientMessage(Component.translatable("message.rttc.grappling_hook.nothing", REACH), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Lets go of the one before. False if there is nothing to hold on to. */
    static boolean shoot(ServerLevel level, Player player) {
        level.getEntitiesOfClass(GrappleHook.class, player.getBoundingBox().inflate(2 * REACH), hook -> hook.owner() == player).forEach(GrappleHook::discard);
        Vec3 eyes = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eyes, eyes.add(player.getLookAngle().scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.6F, 0.6F);
            return false;
        }
        level.addFreshEntity(new GrappleHook(level, player, hit.getLocation()));
        level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.7F, 0.8F);
        level.playSound(null, hit.getBlockPos(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1, 1.2F);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.grappling_hook", REACH).withStyle(ChatFormatting.GRAY));
    }
}
