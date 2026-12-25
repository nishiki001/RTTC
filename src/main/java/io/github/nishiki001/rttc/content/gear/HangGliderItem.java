package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Whoever holds it in either hand while falling glides forwards instead, and goes up in {@link RisingAir}. Needs air, so it is no use on the Moon or Mars. */
public class HangGliderItem extends Item {
    /** In blocks a tick. More than {@link Player}s may sink before the server takes them for cheats who fly. */
    public static final double SINK = 0.08;
    /** What it pulls towards; the air takes a quarter of that away again. */
    private static final double SPEED = 0.6, PULL = 0.2;
    /** How fast it stops a fall (the lift is more than what gravity adds each tick), and how fast one may still be for the server to forgive it. */
    private static final double BRAKE = 0.7, LIFT = 0.2, SOFT = -0.6;

    public HangGliderItem(Properties properties) {
        super(properties);
    }

    /** On both sides. */
    public static boolean glides(Player player) {
        return player.isHolding(ModItems.HANG_GLIDER.get()) && !player.onGround() && (speed(player) < 0 || player.hasEffect(MobEffects.LEVITATION)) && !player.isInWaterOrBubble() && !player.isInLava() && !player.isPassenger()
                && !player.isSpectator() && !player.isFallFlying() && !player.getAbilities().flying && !player.onClimbable() && Planet.of(player.level()) == null;
    }

    /** Upwards. The server only knows how players move from what they tell it. */
    private static double speed(Player player) {
        return player instanceof ServerPlayer server ? server.getKnownMovement().y : player.getY() - player.yo;
    }

    /** After players have moved, because only then it is known where they went: their own game steers for the next tick, the server only takes their fall away. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!glides(player)) {
            return;
        }
        if (!player.level().isClientSide) {
            if (speed(player) > SOFT) {
                player.resetFallDistance();
            }
            RisingAir.lift(player);
        } else if (player.isLocalPlayer()) {
            steer(player);
        }
    }

    static void steer(Player player) {
        Vec3 motion = player.getDeltaMovement(), way = Vec3.directionFromRotation(0, player.getYRot()).scale(SPEED);
        player.setDeltaMovement(motion.x + (way.x - motion.x) * PULL, Math.max(motion.y, Math.min((motion.y + LIFT) * BRAKE, -SINK)), motion.z + (way.z - motion.z) * PULL);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.hang_glider").withStyle(ChatFormatting.GRAY));
    }
}
