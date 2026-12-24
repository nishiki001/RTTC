package io.github.nishiki001.rttc.content.satellite;

import io.github.nishiki001.rttc.content.field.ForceFields;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Calls down the beam of one of the player's own satellites on what they look at. Pointed at the sky, or sneaking, it tells how they are doing. */
public class TargetMarkerItem extends Item {
    private static final int RANGE = 160, STEP = 8, COOLDOWN = 20;

    public TargetMarkerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            BlockPos target = player.isSecondaryUseActive() ? null : target(player);
            player.displayClientMessage(target == null ? status(player) : fire(player, target), true);
            player.getCooldowns().addCooldown(this, COOLDOWN);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    static Component status(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Satellites satellites = Satellites.of(level);
        long now = level.getGameTime();
        int count = satellites.count(player.getUUID()), charged = satellites.charged(player.getUUID(), now);
        if (count == 0) {
            return Component.translatable("message.rttc.satellite.none");
        }
        return charged > 0 ? Component.translatable("message.rttc.satellite.ready", charged, count)
                : Component.translatable("message.rttc.satellite.charging", (satellites.wait(player.getUUID(), now) + 19) / 20);
    }

    private static Component fire(ServerPlayer player, BlockPos target) {
        ServerLevel level = player.serverLevel();
        if (ForceFields.covers(level, Vec3.atCenterOf(target))) {
            return Component.translatable("message.rttc.satellite.protected");
        }
        if (!Satellites.of(level).fire(player.getUUID(), level.getGameTime())) {
            return status(player);
        }
        level.addFreshEntity(new SatelliteBeam(level, target, player));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1, 2);
        return Component.translatable("message.rttc.satellite.fire");
    }

    /** Only through what is loaded. */
    @Nullable
    private static BlockPos target(ServerPlayer player) {
        Vec3 from = player.getEyePosition(), way = player.getLookAngle();
        int far = 0;
        while (far < RANGE && player.level().isLoaded(BlockPos.containing(from.add(way.scale(far + STEP))))) {
            far += STEP;
        }
        BlockHitResult hit = player.level().clip(new ClipContext(from, from.add(way.scale(far)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
        return hit.getType() == HitResult.Type.MISS ? null : hit.getBlockPos();
    }
}
