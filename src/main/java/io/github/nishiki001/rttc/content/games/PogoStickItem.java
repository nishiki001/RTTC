package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Whoever holds it in either hand bounces after a jump: higher each time with the jump key held, lower without. The player's own game does the bouncing, the server only takes the fall away. */
public class PogoStickItem extends Item {
    /** In blocks. */
    static final double HIGHEST = 7;
    /** A lower one is none. */
    private static final double LOWEST = 0.7;
    private static final double MORE = 1.25, PLUS = 0.7, LESS = 0.6;
    /** What gravity and air do to a player in a tick. */
    private static final double GRAVITY = 0.08, FASTEST = 3.92;
    /** Its spring is good for a bit more than its own bounces. */
    private static final float SAFE = 12;

    public PogoStickItem(Properties properties) {
        super(properties);
    }

    /** On both sides. */
    public static boolean rides(Player player) {
        return player.isHolding(ModItems.POGO_STICK.get()) && !player.isPassenger() && !player.isSpectator() && !player.getAbilities().flying && !player.isFallFlying() && !player.isInWaterOrBubble()
                && !player.isInLava() && !player.onClimbable();
    }

    /** How high it goes after a fall from fallen blocks, or 0 if it stays on the ground. */
    public static double height(double fallen, boolean pushes) {
        double next = pushes ? Math.min(HIGHEST, fallen * MORE + PLUS) : fallen * LESS;
        return next < LOWEST || fallen < LOWEST ? 0 : next;
    }

    /** What it takes to get there, in blocks a tick: without air it would be the first part, and the last is because the game counts in ticks. */
    public static double speed(double height) {
        double speed = Math.sqrt(2 * GRAVITY * height);
        return speed * (1 + speed / (3 * FASTEST)) - GRAVITY / 2;
    }

    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !rides(player)) {
            return;
        }
        if (event.getDistance() >= LOWEST) {
            player.level().playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_BLOCK_FALL, SoundSource.PLAYERS, 0.6F, 1.4F); // its own game plays it for itself
        }
        event.setDistance(Math.max(0, event.getDistance() - SAFE));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.pogo_stick").withStyle(ChatFormatting.GRAY));
    }
}
